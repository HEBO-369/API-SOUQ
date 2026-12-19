-- Enforce at most one ACTIVE API key per subscription (allows historical REVOKED/EXPIRED keys)
CREATE UNIQUE INDEX IF NOT EXISTS uq_api_keys_active_subscription
    ON api_keys (subscription_id)
    WHERE status = 'ACTIVE';