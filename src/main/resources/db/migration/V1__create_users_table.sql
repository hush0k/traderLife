CREATE TABLE users
(
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMP WITH TIME ZONE,
    updated_at      TIMESTAMP WITH TIME ZONE,
    username        VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    first_name      VARCHAR(255),
    last_name       VARCHAR(255),
    date_of_birth   DATE,
    experience      BIGINT       NOT NULL DEFAULT 0,
    trader_rank     VARCHAR(255) NOT NULL DEFAULT 'BEGINNER'
);

CREATE UNIQUE INDEX idx_users_username ON users (username);
CREATE UNIQUE INDEX idx_users_email ON users (email);
