-- Ensure pgcrypto extension is available for UUID generation
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS ai_conversation_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id BIGINT REFERENCES organization(org_id) ON DELETE SET NULL,
    user_id BIGINT REFERENCES app_user(user_id) ON DELETE SET NULL,
    upload_id BIGINT REFERENCES report_upload(upload_id) ON DELETE SET NULL,
    summary_id BIGINT REFERENCES summary(summary_id) ON DELETE SET NULL,
    mode VARCHAR(64) NOT NULL,
    tone VARCHAR(32) NOT NULL,
    granularity VARCHAR(32) NOT NULL,
    industry VARCHAR(256) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    description TEXT,
    ai_enhancement BOOLEAN NOT NULL DEFAULT FALSE,
    conversation_id VARCHAR(128) NOT NULL,
    request_payload JSONB NOT NULL,
    response_payload JSONB,
    raw_events JSONB,
    status VARCHAR(16) NOT NULL,
    error_message TEXT,
    duration_ms INTEGER NOT NULL DEFAULT 0,
    total_tokens NUMERIC(20,0) NOT NULL DEFAULT 0,
    total_price_usd NUMERIC(18,6) NOT NULL DEFAULT 0,
    total_price_aud NUMERIC(18,6) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (status IN ('success', 'fallback', 'error')),
    CHECK (duration_ms >= 0),
    CHECK (total_tokens >= 0),
    CHECK (total_price_usd >= 0),
    CHECK (total_price_aud >= 0),
    CHECK (char_length(conversation_id) > 0),
    CHECK (description IS NULL OR char_length(description) <= 2000)
);

CREATE INDEX IF NOT EXISTS idx_ai_conversation_log_conversation_id
    ON ai_conversation_log (conversation_id);

CREATE INDEX IF NOT EXISTS idx_ai_conversation_log_created_at
    ON ai_conversation_log (created_at);

CREATE INDEX IF NOT EXISTS idx_ai_conversation_log_status
    ON ai_conversation_log (status);
