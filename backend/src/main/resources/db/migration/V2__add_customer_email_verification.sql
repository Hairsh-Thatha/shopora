INSERT INTO app_role (code) VALUES ('CUSTOMER') ON CONFLICT (code) DO NOTHING;

CREATE TABLE email_verification_token (
    token_hash CHAR(64) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_email_verification_user ON email_verification_token(user_id, expires_at DESC);
