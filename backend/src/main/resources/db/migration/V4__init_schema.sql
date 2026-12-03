ALTER TABLE api_projects
ADD COLUMN short_description TEXT;

ALTER TABLE api_projects
ADD COLUMN state TEXT;

ALTER TABLE api_projects
ADD COLUMN published_at TIMESTAMP;
-- Add missing columns

ALTER TABLE api_endpoints
ADD COLUMN name VARCHAR(150);

ALTER TABLE api_endpoints
ADD COLUMN description TEXT;

ALTER TABLE api_endpoints
ADD COLUMN normalized_path VARCHAR(500);

ALTER TABLE api_endpoints
ADD COLUMN dummy_output JSONB;

ALTER TABLE api_endpoints
ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE api_endpoints
ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE api_endpoints
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;


-- Update existing columns

ALTER TABLE api_endpoints
ALTER COLUMN io_schema SET NOT NULL;