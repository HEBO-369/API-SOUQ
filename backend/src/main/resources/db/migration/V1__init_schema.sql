
-- 1. Core users and role subtypes
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(150) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    auth_provider VARCHAR(255),
    auth0_user_id VARCHAR(255) UNIQUE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE buyers (
    user_id INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sellers (
    user_id INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    total_revenue DECIMAL(12, 2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    stripe_account_id VARCHAR(255),
    transfers_enabled BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE admins (
    user_id INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    clearance_level VARCHAR(30),
    admin_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Lookup / taxonomy tables
CREATE TABLE categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(100)
);

CREATE TABLE programming_languages (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE frameworks (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(100)
);

-- 3. API projects and junction tables
CREATE TABLE api_projects (
    id SERIAL PRIMARY KEY,
    seller_id INTEGER NOT NULL REFERENCES sellers(user_id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    hosting_type VARCHAR(50),
    external_base_url VARCHAR(500),
    slug VARCHAR(255) UNIQUE,
    gateway_secret VARCHAR(255) NOT NULL,
    total_revenue DECIMAL(12, 2) DEFAULT 0.00,
    status VARCHAR(50),
    thumbnail_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version VARCHAR(20) NOT NULL DEFAULT 'v1',
    short_description TEXT,
    state TEXT,
    published_at TIMESTAMP,
    rejection_reason TEXT,
    reviewed_by INTEGER REFERENCES users(id),
    reviewed_at TIMESTAMP,
    CONSTRAINT chk_gateway_secret_not_blank CHECK (TRIM(gateway_secret) <> '')
);

CREATE TABLE api_categories (
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    category_id INTEGER NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    PRIMARY KEY (api_id, category_id)
);

CREATE TABLE api_languages (
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    language_id INTEGER NOT NULL REFERENCES programming_languages(id) ON DELETE CASCADE,
    PRIMARY KEY (api_id, language_id)
);

CREATE TABLE api_frameworks (
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    framework_id INTEGER NOT NULL REFERENCES frameworks(id) ON DELETE CASCADE,
    PRIMARY KEY (api_id, framework_id)
);

-- 4. API technical details, media and reviews
CREATE TABLE api_deployments (
    id SERIAL PRIMARY KEY,
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    image_file_key VARCHAR(255),
    image_url VARCHAR(500),
    cloud_function_name VARCHAR(255),
    status VARCHAR(50),
    last_error TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deployed_at TIMESTAMP
);

CREATE TABLE api_media (
    id SERIAL PRIMARY KEY,
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    media_url VARCHAR(500) NOT NULL,
    media_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE api_endpoints (
    id SERIAL PRIMARY KEY,
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    http_method VARCHAR(20) NOT NULL,
    path VARCHAR(500),
    io_schema JSONB NOT NULL,
    dummy_input_data JSONB,
    name VARCHAR(150),
    description TEXT,
    normalized_path VARCHAR(500),
    dummy_output JSONB,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE api_analytics (
    id SERIAL PRIMARY KEY,
    api_id INTEGER NOT NULL UNIQUE REFERENCES api_projects(id) ON DELETE CASCADE,
    total_requests BIGINT DEFAULT 0,
    successful_requests BIGINT DEFAULT 0,
    failed_requests BIGINT DEFAULT 0,
    success_rate NUMERIC(5, 4) GENERATED ALWAYS AS (
        CASE WHEN total_requests > 0
             THEN successful_requests::numeric / total_requests
             ELSE 0 END
    ) STORED,
    average_latency_ms DECIMAL(10, 2) DEFAULT 0.00,
    total_response_size_bytes BIGINT DEFAULT 0,
    last_updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE code_reviews (
    id SERIAL PRIMARY KEY,
    admin_id INTEGER NOT NULL REFERENCES admins(user_id),
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    decision VARCHAR(50) NOT NULL,
    comments TEXT,
    review_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Plans, subscriptions and API keys
CREATE TABLE subscription_plans (
    id SERIAL PRIMARY KEY,
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    request_limit INTEGER,
    rate_limit_per_minute INTEGER,
    duration_days INTEGER,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE subscriptions (
    id SERIAL PRIMARY KEY,
    buyer_id INTEGER NOT NULL REFERENCES buyers(user_id),
    api_id INTEGER NOT NULL REFERENCES api_projects(id),
    plan_id INTEGER NOT NULL REFERENCES subscription_plans(id),
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    requests_used INTEGER DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    stripe_checkout_session_id VARCHAR(255),
    request_limit INTEGER,
    rate_limit_per_minute INTEGER,
    purchased_price NUMERIC(12, 2),
    duration_days INTEGER
);

CREATE TABLE api_keys (
    id SERIAL PRIMARY KEY,
    subscription_id INTEGER NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    key_hash VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 6. Payments, billing and webhook idempotency
CREATE TABLE payment_methods (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    purpose VARCHAR(100) NOT NULL,
    provider VARCHAR(100) NOT NULL,
    account_details TEXT,
    is_default BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payment_transactions (
    id SERIAL PRIMARY KEY,
    buyer_id INTEGER NOT NULL REFERENCES buyers(user_id),
    subscription_id INTEGER REFERENCES subscriptions(id),
    payment_method_id INTEGER REFERENCES payment_methods(id),
    amount DECIMAL(12, 2) NOT NULL,
    platform_fee DECIMAL(12, 2) NOT NULL,
    seller_amount DECIMAL(12, 2) NOT NULL,
    external_reference VARCHAR(255),
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50)
);

CREATE TABLE processed_webhook_events (
    event_id VARCHAR(255) PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. Bounties and support tickets
CREATE TABLE bounties (
    id SERIAL PRIMARY KEY,
    buyer_id INTEGER NOT NULL REFERENCES buyers(user_id),
    title VARCHAR(255) NOT NULL,
    requirements TEXT NOT NULL,
    reward_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    rejection_reason TEXT
);

CREATE TABLE bounty_submissions (
    id SERIAL PRIMARY KEY,
    bounty_id INTEGER NOT NULL REFERENCES bounties(id) ON DELETE CASCADE,
    seller_id INTEGER NOT NULL REFERENCES sellers(user_id),
    code_payload TEXT,
    status VARCHAR(50),
    submission_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    api_id INTEGER REFERENCES api_projects(id) ON DELETE SET NULL
);

CREATE TABLE support_tickets (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id),
    api_id INTEGER NOT NULL REFERENCES api_projects(id) ON DELETE CASCADE,
    admin_id INTEGER REFERENCES admins(user_id),
    category VARCHAR(100) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    admin_response TEXT,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP
);

-- 8. Gateway request logs
CREATE TABLE api_request_logs (
    id BIGSERIAL PRIMARY KEY,
    buyer_id INTEGER NOT NULL REFERENCES buyers(user_id),
    subscription_id INTEGER NOT NULL REFERENCES subscriptions(id),
    api_key_id INTEGER NOT NULL REFERENCES api_keys(id),
    api_id INTEGER NOT NULL REFERENCES api_projects(id),
    endpoint_id INTEGER NOT NULL REFERENCES api_endpoints(id),
    status_code INTEGER,
    latency_ms INTEGER,
    response_size_bytes INTEGER,
    error_type VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    country_code VARCHAR(2), -- ISO 3166-1 alpha-2
    request_id VARCHAR(64),
    http_method VARCHAR(10)
);

-- 9. Performance indexes
CREATE INDEX idx_api_projects_seller ON api_projects(seller_id);
CREATE INDEX idx_api_projects_state ON api_projects(state);
CREATE INDEX idx_api_endpoints_api ON api_endpoints(api_id);
CREATE INDEX idx_subscriptions_buyer ON subscriptions(buyer_id);
CREATE INDEX idx_subscriptions_api ON subscriptions(api_id);
CREATE INDEX idx_api_keys_subscription ON api_keys(subscription_id);
CREATE INDEX idx_request_logs_api_created ON api_request_logs(api_id, created_at);
CREATE INDEX idx_request_logs_subscription ON api_request_logs(subscription_id);
CREATE INDEX idx_bounties_buyer_created ON bounties(buyer_id, created_at DESC);
CREATE INDEX idx_bounties_status_created ON bounties(status, created_at DESC);
CREATE INDEX idx_bounty_submissions_bounty ON bounty_submissions(bounty_id);
CREATE INDEX idx_bounty_submissions_api ON bounty_submissions(api_id);
CREATE INDEX idx_bounty_submissions_bounty_seller ON bounty_submissions(bounty_id, seller_id);

CREATE INDEX idx_subscriptions_pending_created
    ON subscriptions (created_at) WHERE status = 'PENDING';
CREATE INDEX idx_subscriptions_active_end_date
    ON subscriptions (end_date) WHERE status = 'ACTIVE';
CREATE INDEX idx_request_logs_analytics_cover
    ON api_request_logs (api_id, created_at DESC, endpoint_id, buyer_id, country_code)
    INCLUDE (status_code, latency_ms);

-- 10. Partial unique indexes / business constraints
CREATE UNIQUE INDEX uq_sellers_stripe_account_id
    ON sellers (stripe_account_id) WHERE stripe_account_id IS NOT NULL;
CREATE UNIQUE INDEX uq_subscriptions_stripe_session_id
    ON subscriptions (stripe_checkout_session_id) WHERE stripe_checkout_session_id IS NOT NULL;
CREATE UNIQUE INDEX uq_subscriptions_active_buyer_api
    ON subscriptions (buyer_id, api_id) WHERE status = 'ACTIVE';
CREATE UNIQUE INDEX uq_payment_transactions_external_ref
    ON payment_transactions (external_reference) WHERE external_reference IS NOT NULL;
CREATE UNIQUE INDEX uq_api_keys_active_subscription
    ON api_keys (subscription_id) WHERE status = 'ACTIVE';
CREATE UNIQUE INDEX uq_api_request_logs_request_id
    ON api_request_logs (request_id) WHERE request_id IS NOT NULL;
