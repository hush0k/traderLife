CREATE TABLE stocks (
                        id UUID PRIMARY KEY,
                        created_at TIMESTAMP NOT NULL,
                        updated_at TIMESTAMP,
                        ticker VARCHAR(20) NOT NULL,
                        name VARCHAR(255) NOT NULL,
                        stock_type VARCHAR(10) NOT NULL,
                        description TEXT,
                        exchange VARCHAR(255),
                        currency VARCHAR(3),
                        sector VARCHAR(255),
                        industry VARCHAR(255),
                        country VARCHAR(255),
                        state VARCHAR(255),
                        city VARCHAR(255),
                        address VARCHAR(255),
                        phone VARCHAR(255),
                        web_url VARCHAR(255),
                        logo_url VARCHAR(255),
                        cusip VARCHAR(255),
                        sedol VARCHAR(255),
                        employee_total INTEGER,
                        ipo DATE,
                        market_capitalization NUMERIC(20, 4),
                        share_outstanding NUMERIC(20, 4),

                        CONSTRAINT uq_stocks_ticker UNIQUE (ticker),
                        CONSTRAINT ck_stocks_ticker_not_blank CHECK (ticker <> ''),
                        CONSTRAINT ck_stocks_ticker_upper CHECK (ticker = UPPER(ticker)),
                        CONSTRAINT ck_stocks_name_not_blank CHECK (name <> ''),
                        CONSTRAINT ck_stocks_stock_type CHECK (stock_type IN ('STOCK', 'ETF')),
                        CONSTRAINT ck_stocks_currency CHECK (currency IS NULL OR currency ~ '^[A-Z]{3}$'),
                        CONSTRAINT ck_stocks_market_cap CHECK (market_capitalization IS NULL OR market_capitalization >= 0),
                        CONSTRAINT ck_stocks_share_outstanding CHECK (share_outstanding IS NULL OR share_outstanding >= 0),
                        CONSTRAINT ck_stocks_employee_total CHECK (employee_total IS NULL OR employee_total >= 0)
);

CREATE INDEX idx_stocks_type_market_cap ON stocks (stock_type, market_capitalization DESC NULLS LAST);
CREATE INDEX idx_stocks_sector_market_cap ON stocks (sector, market_capitalization DESC NULLS LAST);
CREATE INDEX idx_stocks_name_lower ON stocks (LOWER(name) text_pattern_ops);