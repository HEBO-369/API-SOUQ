ALTER TABLE bounties
    ADD COLUMN rejection_reason TEXT;

UPDATE bounties
SET status = 'OPEN'
WHERE status = 'IN_REVIEW';

UPDATE bounty_submissions
SET status = 'CLOSED'
WHERE status = 'PENDING'
  AND bounty_id IN (SELECT id FROM bounties WHERE status IN ('FULFILLED', 'CLOSED'));
