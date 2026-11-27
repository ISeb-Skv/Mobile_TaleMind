from contextlib import asynccontextmanager
from fastapi import FastAPI
from app.db.session import engine, Base
from app.api.endpoints import auth

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Асинхронное создание таблиц при запуске
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield
    # Здесь можно добавить код при выключении
    await engine.dispose()

app = FastAPI(title="TalentMind BFF", version="1.0.0", lifespan=lifespan)

app.include_router(auth.router, prefix="/auth", tags=["Authentication"])

@app.get("/health")
def health_check():
    return {"status": "ok"}