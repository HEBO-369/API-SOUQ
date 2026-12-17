ALTER TABLE subscriptions
    ADD COLUMN request_limit INTEGER,
    ADD COLUMN rate_limit_per_minute INTEGER;


ALTER TABLE api_projects
    ALTER COLUMN gateway_secret SET NOT NULL;
--not blanck on level of data base
ALTER TABLE api_projects
    ADD CONSTRAINT chk_gateway_secret_not_blank
    CHECK (TRIM(gateway_secret) <> '');

    ALTER TABLE api_endpoints
        ALTER COLUMN path DROP NOT NULL;

    ALTER TABLE api_endpoints
        ALTER COLUMN normalized_path DROP NOT NULL;