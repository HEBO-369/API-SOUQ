INSERT INTO users (id, username, email, password, role) VALUES
(9101, 'checkout_seller_ok',   'seller.ok@test.local',   'hashed', 'USER'),
(9102, 'checkout_seller_off',  'seller.off@test.local',  'hashed', 'USER'),
(9103, 'checkout_buyer_one',   'buyer.one@test.local',   'hashed', 'USER'),
(9104, 'checkout_buyer_two',   'buyer.two@test.local',   'hashed', 'USER');

INSERT INTO sellers (user_id, total_revenue, stripe_account_id, transfers_enabled) VALUES
(9101, 0.00, 'acct_test_ready_9101', TRUE),
(9102, 0.00, NULL, FALSE);

INSERT INTO buyers (user_id) VALUES
(9101),
(9103),
(9104);

INSERT INTO api_projects (id, seller_id, title, slug, hosting_type, status, gateway_secret) VALUES
(9101, 9101, 'Checkout OCR API',      'checkout-ocr-api',      'HOSTED', 'PUBLISHED', 'test-secret'),
(9102, 9102, 'Unverified Seller API', 'unverified-seller-api', 'HOSTED', 'PUBLISHED', 'test-secret');

INSERT INTO subscription_plans (id, api_id, name, price, request_limit, rate_limit_per_minute, duration_days, is_active) VALUES
(9101, 9101, 'Pro Monthly',   100.00, 10000, 60, 30, TRUE),
(9102, 9101, 'Legacy Plan',    50.00,  5000, 30, 30, FALSE),
(9103, 9102, 'Starter Plan',   20.00,  1000, 10, 30, TRUE);

INSERT INTO subscriptions (id, buyer_id, api_id, plan_id, purchased_price, duration_days, request_limit, rate_limit_per_minute, status, stripe_checkout_session_id) VALUES
(9101, 9103, 9101, 9101, 100, 30, 10000, 60, 'ACTIVE',  'cs_test_active_9101'),
(9102, 9104, 9101, 9101, 100, 30, 10000, 60, 'PENDING', 'cs_test_pending_9102');