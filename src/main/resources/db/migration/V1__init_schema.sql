-- Resume Studio - Phase 1 Initial Schema

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    location VARCHAR(255),
    linkedin_url VARCHAR(512),
    github_url VARCHAR(512),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE master_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    headline VARCHAR(500),
    summary TEXT,
    embedding_status VARCHAR(32) NOT NULL DEFAULT 'PENDING_SYNC',
    qdrant_point_id UUID,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE master_experiences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES master_profiles(id) ON DELETE CASCADE,
    company_name VARCHAR(255) NOT NULL,
    role_title VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    start_date VARCHAR(50),
    end_date VARCHAR(50),
    bullets TEXT[] NOT NULL DEFAULT '{}',
    display_order INT NOT NULL DEFAULT 0,
    embedding_status VARCHAR(32) NOT NULL DEFAULT 'PENDING_SYNC',
    qdrant_point_ids UUID[] NOT NULL DEFAULT '{}',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE master_projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES master_profiles(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    tech_stack TEXT[] NOT NULL DEFAULT '{}',
    live_url VARCHAR(512),
    repo_url VARCHAR(512),
    bullets TEXT[] NOT NULL DEFAULT '{}',
    display_order INT NOT NULL DEFAULT 0,
    embedding_status VARCHAR(32) NOT NULL DEFAULT 'PENDING_SYNC',
    qdrant_point_ids UUID[] NOT NULL DEFAULT '{}',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE master_skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES master_profiles(id) ON DELETE CASCADE,
    category VARCHAR(150) NOT NULL,
    skills TEXT[] NOT NULL DEFAULT '{}',
    display_order INT NOT NULL DEFAULT 0
);

CREATE TABLE master_educations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES master_profiles(id) ON DELETE CASCADE,
    institution VARCHAR(255) NOT NULL,
    degree VARCHAR(255) NOT NULL,
    duration VARCHAR(100),
    score VARCHAR(50),
    display_order INT NOT NULL DEFAULT 0
);

CREATE TABLE resume_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    template_name VARCHAR(255) NOT NULL,
    sanitized_html TEXT NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE job_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    template_id UUID REFERENCES resume_templates(id) ON DELETE SET NULL,
    company_name VARCHAR(255) NOT NULL,
    role_title VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    application_channel VARCHAR(32) NOT NULL,
    source_url VARCHAR(1024),
    raw_jd_text TEXT,
    extracted_skills TEXT[] NOT NULL DEFAULT '{}',
    matched_skills TEXT[] NOT NULL DEFAULT '{}',
    missing_skills TEXT[] NOT NULL DEFAULT '{}',
    ats_match_score INT,
    recruiter_name VARCHAR(255),
    recruiter_email VARCHAR(255),
    recruiter_phone VARCHAR(50),
    gmail_thread_id VARCHAR(255),
    tailored_content_json JSONB,
    outreach_draft TEXT,
    drive_file_id VARCHAR(255),
    drive_file_url VARCHAR(1024),
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFTED',
    interview_prep_guide JSONB,
    applied_at TIMESTAMPTZ,
    follow_up_due_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_application_channel CHECK (application_channel IN ('PORTAL', 'EMAIL', 'WHATSAPP')),
    CONSTRAINT chk_application_status CHECK (status IN ('DRAFTED', 'APPLIED', 'SCREENING', 'INTERVIEW_SCHEDULED', 'OFFER', 'REJECTED'))
);

CREATE TABLE application_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES job_applications(id) ON DELETE CASCADE,
    from_status VARCHAR(32),
    to_status VARCHAR(32) NOT NULL,
    notes TEXT,
    changed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Partial & Lookup Indexes
CREATE INDEX idx_apps_user_company
    ON job_applications (user_id, LOWER(company_name));

CREATE INDEX idx_apps_recruiter_phone
    ON job_applications (user_id, recruiter_phone)
    WHERE recruiter_phone IS NOT NULL;

CREATE INDEX idx_apps_recruiter_email
    ON job_applications (user_id, LOWER(recruiter_email))
    WHERE recruiter_email IS NOT NULL;

CREATE INDEX idx_apps_gmail_thread
    ON job_applications (gmail_thread_id)
    WHERE gmail_thread_id IS NOT NULL;

CREATE INDEX idx_exp_sync_status
    ON master_experiences (embedding_status)
    WHERE embedding_status <> 'SYNCED';

CREATE INDEX idx_proj_sync_status
    ON master_projects (embedding_status)
    WHERE embedding_status <> 'SYNCED';
