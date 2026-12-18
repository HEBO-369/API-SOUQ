INSERT INTO users (id, username, email, password, role) VALUES
(9301, 'rl_seller',  'rl.seller@test.local',  'hashed', 'USER'),
(9302, 'rl_buyer_1', 'rl.buyer1@test.local',  'hashed', 'USER'),
(9303, 'rl_buyer_2', 'rl.buyer2@test.local',  'hashed', 'USER'),
(9304, 'rl_buyer_3', 'rl.buyer3@test.local',  'hashed', 'USER'),
(9305, 'rl_buyer_4', 'rl.buyer4@test.local',  'hashed', 'USER'),
(9306, 'rl_buyer_5', 'rl.buyer5@test.local',  'hashed', 'USER');

INSERT INTO sellers (user_id, total_revenue, stripe_account_id, transfers_enabled) VALUES
(9301, 0.00, NULL, FALSE);

INSERT INTO buyers (user_id) VALUES (9302), (9303), (9304), (9305), (9306);

INSERT INTO api_projects (id, seller_id, title, slug, hosting_type, external_base_url, gateway_secret, status, state) VALUES
(9301, 9301, 'Rate Limit Test API', 'rl-test-api', 'EXTERNAL', 'http://localhost:9', 'secret', 'PUBLISHED', 'PUBLISHED');

INSERT INTO api_endpoints (id, api_id, http_method, path, io_schema) VALUES
(9301, 9301, 'GET', '/ping', '{}');

INSERT INTO subscription_plans (id, api_id, name, price, request_limit, rate_limit_per_minute, duration_days, is_active) VALUES
(9301, 9301, 'RL Plan', 10.00, 1000, 100, 30, TRUE);

-- Wide dates (a week ago .. a week ahead) so the JVM/DB timezone can never matter.
INSERT INTO subscriptions (id, buyer_id, api_id, plan_id, start_date, end_date, requests_used, status, request_limit, rate_limit_per_minute) VALUES
-- 9301: rate limit 3/min, quota 1000
(9301, 9302, 9301, 9301, NOW() - INTERVAL '7 days', NOW() + INTERVAL '7 days', 0, 'ACTIVE', 1000, 3),
-- 9302: quota 2, rate limit 100/min
(9302, 9303, 9301, 9301, NOW() - INTERVAL '7 days', NOW() + INTERVAL '7 days', 0, 'ACTIVE', 2, 100),
-- 9303: unlimited (both null)
(9303, 9304, 9301, 9301, NOW() - INTERVAL '7 days', NOW() + INTERVAL '7 days', 0, 'ACTIVE', NULL, NULL),
-- 9304: 7 of 10 already used in the DB (used to test recovery after a Redis restart)
(9304, 9305, 9301, 9301, NOW() - INTERVAL '7 days', NOW() + INTERVAL '7 days', 7, 'ACTIVE', 10, 100),
-- 9305: rate limit 50/min, big quota (concurrency test)
(9305, 9306, 9301, 9301, NOW() - INTERVAL '7 days', NOW() + INTERVAL '7 days', 0, 'ACTIVE', 1000, 50),
-- 9306: EXPIRED (the sync job must ignore it)
(9306, 9302, 9301, 9301, NOW() - INTERVAL '30 days', NOW() - INTERVAL '1 day', 5, 'EXPIRED', 1000, 100);

INSERT INTO api_keys (id, subscription_id, key_hash, status) VALUES
(9301, 9301, encode(sha256('rl_key_1'::bytea), 'hex'), 'ACTIVE'),
(9302, 9302, encode(sha256('rl_key_2'::bytea), 'hex'), 'ACTIVE'),
(9303, 9303, encode(sha256('rl_key_3'::bytea), 'hex'), 'ACTIVE'),
(9304, 9304, encode(sha256('rl_key_4'::bytea), 'hex'), 'ACTIVE'),
(9305, 9305, encode(sha256('rl_key_5'::bytea), 'hex'), 'ACTIVE');
