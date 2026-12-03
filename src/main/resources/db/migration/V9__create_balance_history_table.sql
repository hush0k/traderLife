CREATE TABLE balance_history
(
    id             UUID PRIMARY KEY,
    balance_id     UUID                     NOT NULL REFERENCES balance (id) ON DELETE RESTRICT,
    created_at     TIMESTAMP WITH TIME ZONE,
    operation_type VARCHAR(255),
    price          NUMERIC(38, 2),
    quantity       INTEGER,
    transfer_fee   NUMERIC(38, 2),
    total_sum      NUMERIC(38, 2),
    product_info   JSONB,
    currency       VARCHAR(255)
);

CREATE INDEX idx_balance_history_balance_created ON balance_history (balance_id, created_at DESC);
