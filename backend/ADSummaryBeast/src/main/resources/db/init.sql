CREATE TABLE organization (
    org_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    default_industry VARCHAR(100),
    retention_days INT,
    timezone VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE app_user (
    user_id SERIAL PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL UNIQUE, 
    display_name VARCHAR(100),
    role VARCHAR(50),  -- e.g. 'admin', 'viewer'
    organization_id INT REFERENCES organization(org_id) ON DELETE CASCADE,
    mfa_enabled BOOLEAN DEFAULT FALSE,
    timezone VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ========================
-- SAMPLE DATA
-- ========================

INSERT INTO organization (name, default_industry, retention_days, timezone)
VALUES ('Acme Corp', 'Technology', 365, 'UTC');

INSERT INTO app_user (email, password, display_name, role, organization_id, mfa_enabled, timezone)
VALUES 
  ('alice@example.com', 'password123', 'Alice', 'admin', 1, TRUE, 'UTC'),
  ('bob@example.com', 'password123', 'Bob', 'viewer', 1, FALSE, 'UTC');
