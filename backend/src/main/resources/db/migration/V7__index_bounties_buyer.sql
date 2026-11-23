CREATE INDEX IF NOT EXISTS idx_bounties_buyer_created
    ON bounties (buyer_id, created_at DESC);
