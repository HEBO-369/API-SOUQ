-- Admin review: who decided, when, and why a project was rejected.

ALTER TABLE api_projects ADD COLUMN IF NOT EXISTS rejection_reason TEXT;
ALTER TABLE api_projects ADD COLUMN IF NOT EXISTS reviewed_by INTEGER REFERENCES users(id);
ALTER TABLE api_projects ADD COLUMN IF NOT EXISTS reviewed_at TIMESTAMP;

-- Only copy values supported by ApiProjectStatus into the enum-mapped state column.
UPDATE api_projects
SET state = UPPER(TRIM(status))
WHERE state IS NULL
  AND UPPER(TRIM(status)) IN ('DRAFT', 'ARCHIVED', 'PUBLISHED', 'PENDING_REVIEW', 'REJECTED');

CREATE INDEX IF NOT EXISTS idx_api_projects_state ON api_projects(state);
