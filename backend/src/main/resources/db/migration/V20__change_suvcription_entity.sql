ALTER TABLE subscriptions
    ADD COLUMN request_limit INTEGER,
    ADD COLUMN rate_limit_per_minute INTEGER;