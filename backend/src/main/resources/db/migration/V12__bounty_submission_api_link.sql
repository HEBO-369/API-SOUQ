ALTER TABLE bounty_submissions
    ADD COLUMN IF NOT EXISTS api_id INTEGER REFERENCES api_projects(id) ON DELETE SET NULL;

ALTER TABLE bounty_submissions
    ALTER COLUMN code_payload DROP NOT NULL;

UPDATE bounty_submissions
SET status = 'ACCEPTED'
WHERE status = 'APPROVED';

CREATE INDEX IF NOT EXISTS idx_bounty_submissions_api
    ON bounty_submissions(api_id);

CREATE INDEX IF NOT EXISTS idx_bounty_submissions_bounty_seller
    ON bounty_submissions(bounty_id, seller_id);
