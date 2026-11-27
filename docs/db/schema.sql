-- Таблица рекрутеров
CREATE TABLE recruiters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Таблица кандидатов (кэш из API TalentMind)
CREATE TABLE candidates (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    vacancy_id VARCHAR(50) NOT NULL
);

-- Таблица согласий (для 152-ФЗ и FR-05)
CREATE TABLE consents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id VARCHAR(50) REFERENCES candidates(id),
    recruiter_id UUID REFERENCES recruiters(id),
    is_granted BOOLEAN DEFAULT TRUE,
    granted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Таблица интервью (отслеживание статусов)
CREATE TABLE interviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    talentmind_interview_id VARCHAR(50) UNIQUE,
    recruiter_id UUID REFERENCES recruiters(id),
    candidate_id VARCHAR(50) REFERENCES candidates(id),
    original_file_format VARCHAR(10),
    s3_file_key VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'uploaded',
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_interviews_status ON interviews(status);
CREATE INDEX idx_interviews_recruiter ON interviews(recruiter_id);