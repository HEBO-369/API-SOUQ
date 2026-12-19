-- Historical requests predate request IDs and may have NULL IDs.
CREATE UNIQUE INDEX uq_api_request_logs_request_id
    ON api_request_logs (request_id) WHERE request_id IS NOT NULL;

DROP INDEX IF EXISTS idx_request_logs_request_id;
