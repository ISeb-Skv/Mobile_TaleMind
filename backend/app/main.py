from contextlib import asynccontextmanager
from fastapi import FastAPI
from app.db.session import engine, Base
from app.api.endpoints import auth, upload, webhook
from app.services.cleanup_service import scheduler

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Создание таблиц
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    
    # Запуск планировщика очистки
    scheduler.start()
    yield
    # Остановка при выключении
    scheduler.shutdown()
    await engine.dispose()

app = FastAPI(title="TalentMind BFF", version="1.0.0", lifespan=lifespan)

app.include_router(auth.router, prefix="/auth", tags=["Authentication"])
app.include_router(upload.router, tags=["Upload"])
app.include_router(webhook.router, tags=["Webhooks"])

@app.get("/health")
def health_check():
    return {"status": "ok"}