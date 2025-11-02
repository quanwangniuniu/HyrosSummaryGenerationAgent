CREATE TABLE report_upload (
    upload_id        BIGSERIAL PRIMARY KEY,        -- unique identifier
    organization_id  BIGINT  NOT NULL REFERENCES organization(org_id) ON DELETE CASCADE,            -- delete uploads if org is deleted
    owner_user_id    BIGINT REFERENCES app_user(user_id) ON DELETE SET NULL,           -- keep upload but null out owner
    industry        VARCHAR(100),
    description VARCHAR(100),                 -- e.g. text/csv, application/vnd.ms-excel

    file_name        VARCHAR(255) NOT NULL,        -- original filename
    mime_type        VARCHAR(100),                 -- e.g. text/csv, application/vnd.ms-excel
    file_size_bytes  BIGINT NOT NULL,              -- size of uploaded file in bytes
    file_data        BYTEA,                        -- raw file bytes (optional if pointer used)
    storage_pointer  VARCHAR(512),                 -- optional URL/path to external storage
    reporting_start  DATE,
    reporting_end    DATE,
    rows_count       INTEGER,
    status           VARCHAR(50) NOT NULL DEFAULT 'pending',
    validation_errors TEXT,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ingested_at      TIMESTAMPTZ,
    is_public BOOLEAN,
    auto_process BOOLEAN
);
