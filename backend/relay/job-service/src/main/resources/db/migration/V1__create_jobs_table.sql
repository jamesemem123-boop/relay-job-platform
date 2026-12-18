CREATE TABLE IF NOT EXISTS jobs (
    id               BIGSERIAL PRIMARY KEY,
    recruiter_id     BIGINT        NOT NULL,
    title            VARCHAR(255)  NOT NULL,
    company          VARCHAR(255)  NOT NULL,
    description      VARCHAR(4000) NOT NULL,
    location         VARCHAR(255)  NOT NULL,
    experience_years INTEGER       NOT NULL,
    salary           BIGINT        NOT NULL,
    skills           VARCHAR(1000),
    status           VARCHAR(255)  NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    published_at     TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_jobs_status ON jobs (status);
CREATE INDEX IF NOT EXISTS idx_jobs_recruiter ON jobs (recruiter_id);
