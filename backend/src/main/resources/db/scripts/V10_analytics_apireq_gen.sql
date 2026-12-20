-- 1. Assign realistic country codes to existing dummy request logs
UPDATE api_request_logs
SET country_code = (ARRAY['EG', 'US', 'DE', 'AE', 'GB', 'SA'])[1 + (id % 6)]
WHERE country_code IS NULL;

-- 2. Sync the api_analytics rollup table with existing dummy logs
INSERT INTO api_analytics (
    api_id, total_requests, successful_requests, failed_requests,
    average_latency_ms, total_response_size_bytes, last_updated_at
)
SELECT
    api_id,
    COUNT(*) AS total_requests,
    COUNT(*) FILTER (WHERE status_code >= 200 AND status_code < 400) AS successful_requests,
    COUNT(*) FILTER (WHERE status_code >= 400) AS failed_requests,
    COALESCE(ROUND(AVG(latency_ms), 2), 0.00) AS average_latency_ms,
    COALESCE(SUM(response_size_bytes), 0) AS total_response_size_bytes,
    CURRENT_TIMESTAMP
FROM api_request_logs
GROUP BY api_id
ON CONFLICT (api_id) DO UPDATE SET
    total_requests = EXCLUDED.total_requests,
    successful_requests = EXCLUDED.successful_requests,
    failed_requests = EXCLUDED.failed_requests,
    average_latency_ms = EXCLUDED.average_latency_ms,
    total_response_size_bytes = EXCLUDED.total_response_size_bytes,
    last_updated_at = CURRENT_TIMESTAMP;