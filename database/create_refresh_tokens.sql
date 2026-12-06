CREATE TABLE refresh_tokens (

    token_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- Email of the student or employee who owns this token.
    user_email VARCHAR(255) NOT NULL,

    -- SHA-256 hash of the actual refresh token.
    token_hash VARCHAR(64) NOT NULL UNIQUE,

    -- Groups rotated tokens belonging to the same login session.
    token_family UUID NOT NULL,

    -- When this refresh token expires.
    expires_at TIMESTAMPTZ NOT NULL,

    -- NULL means active; a timestamp means revoked.
    revoked_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Quickly find refresh tokens belonging to a user.
CREATE INDEX idx_refresh_tokens_user_email
ON refresh_tokens(user_email);

-- Quickly find all tokens belonging to one login session.
CREATE INDEX idx_refresh_tokens_family
ON refresh_tokens(token_family);
