from pydantic import BaseModel, EmailStr
from datetime import datetime
from typing import Optional

class UserCreate(BaseModel):
    email: EmailStr
    password: str

class UserResponse(BaseModel):
    id: str
    email: EmailStr
    class Config:
        from_attributes = True

class Token(BaseModel):
    access_token: str
    token_type: str

class InterviewResponse(BaseModel):
    id: str
    candidate_id: str
    status: str
    created_at: datetime
    error_message: Optional[str] = None

    class Config:
        from_attributes = True