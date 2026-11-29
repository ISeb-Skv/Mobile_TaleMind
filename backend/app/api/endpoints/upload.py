import uuid
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from app.db.session import get_db
from app.models import Recruiter, Candidate, Consent, Interview
from app.api.deps import get_current_user
from app.services.s3_service import upload_file_to_s3, generate_presigned_url
from app.services.tm_service import send_interview_to_talentmind
from app.schemas.auth import Token
from typing import List
from sqlalchemy import desc
from app.schemas.auth import InterviewResponse

router = APIRouter()

@router.post("/upload")
async def upload_recording(
    candidate_id: str = Form(...),
    vacancy_id: str = Form(...),
    consent_granted: bool = Form(...),
    file: UploadFile = File(...),
    current_user: Recruiter = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    if not consent_granted:
        raise HTTPException(status_code=400, detail="Consent from candidate is required.")

    # Проверяем кандидата
    result = await db.execute(select(Candidate).where(Candidate.id == candidate_id))
    candidate = result.scalars().first()
    if not candidate:
        raise HTTPException(status_code=404, detail="Candidate not found in local cache.")

    # Сохраняем согласие
    new_consent = Consent(candidate_id=candidate_id, recruiter_id=current_user.id)
    db.add(new_consent)
    
    # Готовим файл
    file_extension = file.filename.split('.')[-1] if '.' in file.filename else 'm4a'
    s3_key = f"recordings/{current_user.id}/{uuid.uuid4()}.{file_extension}"
    
    try:
        upload_file_to_s3(file.file, s3_key, file.content_type)
    except Exception as e:
        await db.rollback()
        raise HTTPException(status_code=500, detail=f"Failed to upload to S3: {str(e)}")

    # Создаем запись в БД
    new_interview = Interview(
        recruiter_id=current_user.id,
        candidate_id=candidate_id,
        original_file_format=file_extension,
        s3_file_key=s3_key,
        status="uploaded"
    )
    db.add(new_interview)
    await db.commit()
    await db.refresh(new_interview)

    media_url = generate_presigned_url(s3_key, expiration=3600)

    # в TalentMind
    try:
        tm_response = await send_interview_to_talentmind(candidate_id, vacancy_id, media_url)
        new_interview.talentmind_interview_id = tm_response.get("id")
        new_interview.status = "processing"
        await db.commit()
    except Exception as e:
        new_interview.status = "failed"
        new_interview.error_message = str(e)
        await db.commit()
        raise HTTPException(status_code=502, detail="Failed to reach TalentMind API")

    return {
        "interview_id": new_interview.id,
        "status": new_interview.status,
        "media_url": media_url
    }

@router.get("/interviews", response_model=List[InterviewResponse])
async def get_interviews(
    current_user: Recruiter = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    # Получаем все интервью текущего рекрутера, сортируем по дате (новые сверху)
    result = await db.execute(
        select(Interview)
        .where(Interview.recruiter_id == current_user.id)
        .order_by(desc(Interview.created_at))
    )
    interviews = result.scalars().all()
    return interviews