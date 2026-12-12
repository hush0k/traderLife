CREATE TABLE portfolios
(
    id                       UUID PRIMARY KEY,
    created_at               TIMESTAMP WITH TIME ZONE,
    updated_at               TIMESTAMP WITH TIME ZONE,
    user_id                  UUID           NOT NULL,
    total_price              NUMERIC(38, 2) DEFAULT 0,
    entire_change            NUMERIC(38, 2) DEFAULT 0,
    entire_change_percentage NUMERIC(38, 2) DEFAULT 0,
    currency                 VARCHAR(255)   DEFAULT 'USD'
);

CREATE INDEX idx_portfolios_user ON portfolios (user_id);

CREATE TABLE my_stocks
(
    id             UUID PRIMARY KEY,
    created_at     TIMESTAMP WITH TIME ZONE,
    updated_at     TIMESTAMP WITH TIME ZONE,
    portfolio_id   UUID           NOT NULL REFERENCES portfolios (id) ON DELETE CASCADE,
    stock_ticker   VARCHAR(255)   NOT NULL,
    quantity       INTEGER        NOT NULL,
    purchase_price NUMERIC(38, 2) NOT NULL,
    CONSTRAINT chk_my_stocks_quantity_positive CHECK (quantity > 0)
);

CREATE INDEX idx_my_stocks_portfolio ON my_stocks (portfolio_id);
