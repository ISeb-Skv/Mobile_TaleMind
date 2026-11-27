from apscheduler.schedulers.asyncio import AsyncIOScheduler
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.future import select
from datetime import datetime, timedelta
from app.db.session import AsyncSessionLocal
from app.models import Interview
from app.services.s3_service import delete_file_from_s3

scheduler = AsyncIOScheduler()

async def cleanup_old_files():
    async with AsyncSessionLocal() as db:
        cutoff = datetime.utcnow() - timedelta(hours=24)
        result = await db.execute(
            select(Interview).where(
                Interview.created_at < cutoff,
                Interview.s3_file_key.isnot(None),
                Interview.status != "completed"
            )
        )
        old_interviews = result.scalars().all()
        
        for interview in old_interviews:
            delete_file_from_s3(interview.s3_file_key)
            interview.s3_file_key = None
            await db.commit()
            
        print(f"Cleanup completed. Processed {len(old_interviews)} old files.")

# Запускаем каждый час
scheduler.add_job(cleanup_old_files, 'interval', hours=1)