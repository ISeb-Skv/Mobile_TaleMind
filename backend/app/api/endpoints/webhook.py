from fastapi import APIRouter, Depends, HTTPException, Request
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from app.db.session import get_db
from app.models import Interview, Candidate
from app.services.tm_service import get_interview_status
from app.services.s3_service import delete_file_from_s3
from app.services.push_service import send_push_notification
from app.core.config import settings

router = APIRouter()

@router.post("/webhook/talentmind")
async def talentmind_webhook(request: Request, db: AsyncSession = Depends(get_db)):
    # 1. Проверка секрета
    secret = request.headers.get("X-Webhook-Secret")
    if secret != settings.WEBHOOK_SECRET:
        raise HTTPException(status_code=403, detail="Invalid webhook secret")

    payload = await request.json()
    tm_interview_id = payload.get("id")
    
    if not tm_interview_id:
        raise HTTPException(status_code=400, detail="Missing interview id")

    # 2. Находим интервью
    result = await db.execute(select(Interview).where(Interview.talentmind_interview_id == tm_interview_id))
    interview = result.scalars().first()
    
    if not interview:
        return {"status": "ignored"}

    # 3. Верификация статуса
    try:
        tm_data = await get_interview_status(tm_interview_id)
        real_status = tm_data.get("status")
        
        interview.status = real_status
        
        # 4. Если готово/упало — удаляем файл
        if real_status in ["completed", "failed"]:
            if interview.s3_file_key:
                delete_file_from_s3(interview.s3_file_key)
                interview.s3_file_key = None
            
            if real_status == "completed":
                cand_result = await db.execute(select(Candidate).where(Candidate.id == interview.candidate_id))
                candidate = cand_result.scalars().first()
                await send_push_notification(interview.recruiter_id, candidate.name if candidate else "Кандидат")
                
        await db.commit()
    except Exception as e:
        print(f"Webhook processing error: {e}")
        raise HTTPException(status_code=500, detail="Internal server error")

    return {"status": "success"}