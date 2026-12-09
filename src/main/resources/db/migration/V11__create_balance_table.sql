CREATE TABLE balance
(
    id             UUID PRIMARY KEY,
    created_at     TIMESTAMP WITH TIME ZONE,
    updated_at     TIMESTAMP WITH TIME ZONE,
    user_id        UUID           NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    balance        NUMERIC(38, 2) NOT NULL DEFAULT 0,
    balance_status VARCHAR(255)   NOT NULL,
    currency       VARCHAR(255)   NOT NULL,
    deleted_at     TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_balance_non_negative CHECK (balance >= 0)
);

CREATE INDEX idx_balance_user ON balance (user_id);
CREATE UNIQUE INDEX idx_balance_user_currency ON balance (user_id, currency) WHERE deleted_at IS NULL;
