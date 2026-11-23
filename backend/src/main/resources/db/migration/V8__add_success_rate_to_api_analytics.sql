ALTER TABLE api_analytics
    ADD COLUMN success_rate NUMERIC(5, 4)
    GENERATED ALWAYS AS (
        CASE WHEN total_requests > 0
             THEN successful_requests::numeric / total_requests
             ELSE 0 END
    ) STORED;