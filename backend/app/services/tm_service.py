import httpx
from app.core.config import settings

async def send_interview_to_talentmind(candidate_id: str, vacancy_id: str, media_url: str):
    headers = {
        "Authorization": f"Bearer {settings.TALENTMIND_API_KEY}",
        "Content-Type": "application/json"
    }
    payload = {
        "candidate_id": candidate_id,
        "vacancy_id": vacancy_id,
        "media_url": media_url
    }
    
    async with httpx.AsyncClient() as client:
        try:
            response = await client.post(
                f"{settings.TALENTMIND_API_URL}/interviews",
                json=payload,
                headers=headers,
                timeout=30.0
            )
            response.raise_for_status()
            return response.json()
        except Exception as e:
            print(f"TalentMind API Error: {str(e)}")
            raise

async def get_interview_status(talentmind_id: str):
    headers = {"Authorization": f"Bearer {settings.TALENTMIND_API_KEY}"}
    async with httpx.AsyncClient() as client:
        response = await client.get(
            f"{settings.TALENTMIND_API_URL}/interviews/{talentmind_id}",
            headers=headers
        )
        response.raise_for_status()
        return response.json()