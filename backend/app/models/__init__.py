import uuid
from sqlalchemy import Column, String, Boolean, DateTime, ForeignKey, Text
from sqlalchemy.sql import func
from app.db.session import Base

class Recruiter(Base):
    __tablename__ = "recruiters"
    id = Column(String, primary_key=True, default=lambda: str(uuid.uuid4()))
    email = Column(String, unique=True, index=True, nullable=False)
    password_hash = Column(String, nullable=False)
    created_at = Column(DateTime(timezone=True), server_default=func.now())

class Candidate(Base):
    __tablename__ = "candidates"
    id = Column(String, primary_key=True)
    name = Column(String, nullable=False)
    phone = Column(String)
    vacancy_id = Column(String, nullable=False)

class Consent(Base):
    __tablename__ = "consents"
    id = Column(String, primary_key=True, default=lambda: str(uuid.uuid4()))
    candidate_id = Column(String, ForeignKey("candidates.id"))
    recruiter_id = Column(String, ForeignKey("recruiters.id"))
    is_granted = Column(Boolean, default=True)
    granted_at = Column(DateTime(timezone=True), server_default=func.now())

class Interview(Base):
    __tablename__ = "interviews"
    id = Column(String, primary_key=True, default=lambda: str(uuid.uuid4()))
    talentmind_interview_id = Column(String, unique=True, nullable=True)
    recruiter_id = Column(String, ForeignKey("recruiters.id"))
    candidate_id = Column(String, ForeignKey("candidates.id"))
    original_file_format = Column(String)
    s3_file_key = Column(String)
    status = Column(String, default="uploaded")
    error_message = Column(Text, nullable=True)
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), onupdate=func.now())