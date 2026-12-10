-- 1. Add project-level version (existing rows automatically get 'v1')
ALTER TABLE api_projects
ADD COLUMN IF NOT EXISTS version VARCHAR(20) NOT NULL DEFAULT 'v1';

-- 2. Add request-level origin tracking
ALTER TABLE api_request_logs
ADD COLUMN IF NOT EXISTS country_code VARCHAR(2);

-- 3. Add the composite covering index for fast analytics queries
CREATE INDEX IF NOT EXISTS idx_request_logs_analytics_cover
ON api_request_logs (api_id, created_at DESC, endpoint_id, buyer_id, country_code)
INCLUDE (status_code, latency_ms);