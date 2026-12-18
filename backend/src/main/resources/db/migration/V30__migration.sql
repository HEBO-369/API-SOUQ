ALTER TABLE api_request_logs
    ADD COLUMN IF NOT EXISTS request_id VARCHAR(64),
    ADD COLUMN IF NOT EXISTS http_method VARCHAR(10);

CREATE INDEX IF NOT EXISTS idx_request_logs_request_id
    ON api_request_logs (request_id)
    WHERE request_id IS NOT NULL;