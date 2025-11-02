-- SUMMARY_TEMPLATE
CREATE TABLE IF NOT EXISTS summary_template (
                                                template_id      BIGSERIAL PRIMARY KEY,
                                                organization_id  BIGINT NOT NULL,
                                                owner_user_id    BIGINT,
                                                name             VARCHAR(255) NOT NULL,
                                                config           JSONB,
                                                shared           BOOLEAN NOT NULL DEFAULT FALSE,
                                                created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                                CONSTRAINT fk_template_org   FOREIGN KEY (organization_id) REFERENCES organization(org_id) ON DELETE CASCADE,
                                                CONSTRAINT fk_template_owner FOREIGN KEY (owner_user_id)   REFERENCES "app_user"(user_id)     ON DELETE SET NULL
    );
CREATE INDEX IF NOT EXISTS idx_summary_template_org      ON summary_template(organization_id);
CREATE INDEX IF NOT EXISTS idx_summary_template_owner    ON summary_template(owner_user_id);
CREATE INDEX IF NOT EXISTS idx_summary_template_shared   ON summary_template(shared);
CREATE INDEX IF NOT EXISTS idx_summary_template_created  ON summary_template(created_at);
CREATE INDEX IF NOT EXISTS idx_summary_template_config_gin ON summary_template USING GIN (config);

-- SUMMARY
CREATE TABLE IF NOT EXISTS summary (
                                       summary_id       BIGSERIAL PRIMARY KEY,
                                       organization_id  BIGINT NOT NULL,
                                       owner_user_id    BIGINT,
                                       name             VARCHAR(255),
                                        template_id      BIGINT,
                                        tone             VARCHAR(64),
                                        metrics_selected JSONB,
                                        granularity      VARCHAR(64),
                                        content          TEXT,
                                        visuals          JSONB,
                                        token_cost       NUMERIC(12,2),
                                        status           VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                                        generated_at     TIMESTAMPTZ,
                                        created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                        CONSTRAINT fk_summary_org      FOREIGN KEY (organization_id) REFERENCES organization(org_id)     ON DELETE CASCADE,
                                        CONSTRAINT fk_summary_owner    FOREIGN KEY (owner_user_id)   REFERENCES "app_user"(user_id)          ON DELETE SET NULL,
                                        CONSTRAINT fk_summary_template FOREIGN KEY (template_id)     REFERENCES summary_template(template_id) ON DELETE SET NULL
    );
CREATE INDEX IF NOT EXISTS idx_summary_org        ON summary(organization_id);
CREATE INDEX IF NOT EXISTS idx_summary_owner      ON summary(owner_user_id);
CREATE INDEX IF NOT EXISTS idx_summary_template   ON summary(template_id);
CREATE INDEX IF NOT EXISTS idx_summary_status     ON summary(status);
CREATE INDEX IF NOT EXISTS idx_summary_generated  ON summary(generated_at);
CREATE INDEX IF NOT EXISTS idx_summary_metrics_gin ON summary USING GIN (metrics_selected);
CREATE INDEX IF NOT EXISTS idx_summary_visuals_gin ON summary USING GIN (visuals);

-- SUMMARY_REPORT_LINK
CREATE TABLE IF NOT EXISTS summary_report_link (
                                                   id         BIGSERIAL PRIMARY KEY,
                                                   summary_id BIGINT NOT NULL,
                                                   upload_id  BIGINT NOT NULL,
                                                   CONSTRAINT fk_link_summary FOREIGN KEY (summary_id) REFERENCES summary(summary_id)         ON DELETE CASCADE,
                                                    CONSTRAINT fk_link_upload  FOREIGN KEY (upload_id)  REFERENCES report_upload(upload_id)    ON DELETE CASCADE,
                                                    CONSTRAINT uq_summary_upload UNIQUE (summary_id, upload_id)
    );
CREATE INDEX IF NOT EXISTS idx_link_summary ON summary_report_link(summary_id);
CREATE INDEX IF NOT EXISTS idx_link_upload  ON summary_report_link(upload_id);

-- COMMENT
CREATE TABLE IF NOT EXISTS comment (
                                       comment_id     BIGSERIAL PRIMARY KEY,
                                       summary_id     BIGINT NOT NULL,
                                       author_user_id BIGINT,
                                       body           TEXT NOT NULL,
                                       resolved       BOOLEAN NOT NULL DEFAULT FALSE,
                                       created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                        CONSTRAINT fk_comment_summary FOREIGN KEY (summary_id)     REFERENCES summary(summary_id) ON DELETE CASCADE,
                                        CONSTRAINT fk_comment_author  FOREIGN KEY (author_user_id) REFERENCES "app_user"(user_id)     ON DELETE SET NULL
    );
CREATE INDEX IF NOT EXISTS idx_comment_summary  ON comment(summary_id);
CREATE INDEX IF NOT EXISTS idx_comment_author   ON comment(author_user_id);
CREATE INDEX IF NOT EXISTS idx_comment_resolved ON comment(resolved);

-- INSIGHT
CREATE TABLE IF NOT EXISTS insight (
                                       insight_id        BIGSERIAL PRIMARY KEY,
                                       organization_id   BIGINT NOT NULL,
                                       upload_id         BIGINT,
                                       summary_id        BIGINT,
                                       severity          VARCHAR(32),
                                        message           TEXT NOT NULL,
                                        suggested_actions TEXT,
                                        supporting_rows   JSONB,
                                        detected_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                        CONSTRAINT fk_insight_org     FOREIGN KEY (organization_id) REFERENCES organization(org_id)     ON DELETE CASCADE,
                                        CONSTRAINT fk_insight_upload  FOREIGN KEY (upload_id)      REFERENCES report_upload(upload_id)  ON DELETE SET NULL,
                                        CONSTRAINT fk_insight_summary FOREIGN KEY (summary_id)     REFERENCES summary(summary_id)       ON DELETE SET NULL
    );
CREATE INDEX IF NOT EXISTS idx_insight_org      ON insight(organization_id);
CREATE INDEX IF NOT EXISTS idx_insight_upload   ON insight(upload_id);
CREATE INDEX IF NOT EXISTS idx_insight_summary  ON insight(summary_id);
CREATE INDEX IF NOT EXISTS idx_insight_severity ON insight(severity);
CREATE INDEX IF NOT EXISTS idx_insight_detected ON insight(detected_at);
CREATE INDEX IF NOT EXISTS idx_insight_rows_gin ON insight USING GIN (supporting_rows);

-- SHARE_LINK
CREATE TABLE IF NOT EXISTS share_link (
                                          share_id   BIGSERIAL PRIMARY KEY,
                                          summary_id BIGINT NOT NULL,
                                          token      VARCHAR(128) NOT NULL,
                                            expires_at TIMESTAMPTZ,
                                            revoked    BOOLEAN NOT NULL DEFAULT FALSE,
                                            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                            CONSTRAINT fk_share_summary FOREIGN KEY (summary_id) REFERENCES summary(summary_id) ON DELETE CASCADE,
                                            CONSTRAINT uq_share_token UNIQUE (token)
    );
CREATE INDEX IF NOT EXISTS idx_share_summary ON share_link(summary_id);
CREATE INDEX IF NOT EXISTS idx_share_revoked ON share_link(revoked);
CREATE INDEX IF NOT EXISTS idx_share_expires ON share_link(expires_at);
