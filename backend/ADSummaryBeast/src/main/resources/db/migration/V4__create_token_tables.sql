-- Token Wallet Table
CREATE TABLE IF NOT EXISTS token_wallet (
                                            wallet_id BIGSERIAL PRIMARY KEY,
                                            user_id BIGINT,
                                            organization_id BIGINT NOT NULL,
                                            balance DECIMAL(19,2) NOT NULL DEFAULT 0,
                                            updated_at TIMESTAMP WITH TIME ZONE,
                                            version BIGINT DEFAULT 0,
                                            CONSTRAINT unique_user_org UNIQUE (user_id, organization_id)
);

-- Token Transaction Table
CREATE TABLE IF NOT EXISTS token_transaction (
                                                 tx_id BIGSERIAL PRIMARY KEY,
                                                 wallet_id BIGINT NOT NULL,
                                                 tx_type VARCHAR(50) NOT NULL,
                                                 amount DECIMAL(19,2) NOT NULL,
                                                 reference VARCHAR(100),
                                                 metadata JSONB,
                                                 created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                 CONSTRAINT fk_wallet FOREIGN KEY (wallet_id) REFERENCES token_wallet(wallet_id)
);

-- Purchase Table
CREATE TABLE IF NOT EXISTS purchase (
                                        purchase_id BIGSERIAL PRIMARY KEY,
                                        organization_id BIGINT NOT NULL,
                                        user_id BIGINT NOT NULL,
                                        payment_provider_id VARCHAR(255),
                                        package_name VARCHAR(100),
                                        tokens_granted INTEGER,
                                        amount_paid DECIMAL(19,2),
                                        currency VARCHAR(3) DEFAULT 'USD',
                                        status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                                        stripe_session_id VARCHAR(255),
                                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Audit Event Table
CREATE TABLE IF NOT EXISTS audit_event (
                                           audit_id BIGSERIAL PRIMARY KEY,
                                           organization_id BIGINT,
                                           user_id BIGINT,
                                           action VARCHAR(100) NOT NULL,
                                           details JSONB,
                                           ip_address VARCHAR(45),
                                           created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create Index
CREATE INDEX idx_wallet_user ON token_wallet(user_id);
CREATE INDEX idx_wallet_org ON token_wallet(organization_id);
CREATE INDEX idx_tx_wallet ON token_transaction(wallet_id);
CREATE INDEX idx_tx_created ON token_transaction(created_at);
CREATE INDEX idx_purchase_org ON purchase(organization_id);
CREATE INDEX idx_purchase_user ON purchase(user_id);
CREATE INDEX idx_purchase_status ON purchase(status);
CREATE INDEX idx_audit_org ON audit_event(organization_id);
CREATE INDEX idx_audit_user ON audit_event(user_id);
CREATE INDEX idx_audit_action ON audit_event(action);
CREATE INDEX idx_audit_created ON audit_event(created_at);

-- JSONB Index
CREATE INDEX idx_tx_metadata_gin ON token_transaction USING GIN (metadata);
CREATE INDEX idx_audit_details_gin ON audit_event USING GIN (details);
