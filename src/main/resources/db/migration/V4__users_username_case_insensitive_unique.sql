DROP INDEX idx_users_username;
CREATE UNIQUE INDEX idx_users_username_lower ON users (lower(username));
