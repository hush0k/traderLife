ALTER TABLE stocks
    ADD COLUMN popularity_rank INTEGER,
    ADD COLUMN price NUMERIC(19, 4),
    ADD COLUMN change_percent NUMERIC(10, 4),
    ADD COLUMN price_updated_at TIMESTAMP;

ALTER TABLE stocks
    ADD CONSTRAINT ck_stocks_popularity_rank CHECK (popularity_rank IS NULL OR popularity_rank > 0);

CREATE INDEX idx_stocks_type_rank ON stocks (stock_type, popularity_rank) WHERE popularity_rank IS NOT NULL;

UPDATE stocks SET popularity_rank = v.r
FROM (VALUES
          ('AAPL', 1), ('MSFT', 2), ('NVDA', 3), ('AMZN', 4), ('GOOGL', 5),
          ('META', 6), ('TSLA', 7), ('BRK.B', 8), ('JPM', 9), ('V', 10),
          ('SPY', 1), ('QQQ', 2), ('VOO', 3), ('VTI', 4), ('IWM', 5),
          ('GLD', 6), ('VEA', 7), ('BND', 8), ('ARKK', 9), ('SCHD', 10)
     ) AS v(t, r)
WHERE stocks.ticker = v.t;