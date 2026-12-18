INSERT INTO users (
    id,
    password,
    role,
    auth_provider,
    username,
    email,
    auth0_user_id,
    first_name,
    last_name
)
VALUES (
    9001,
    'XXXXXXXXXXXXXXXXX',
    'USER',
    'LOCAL',
    'test_seller_9001',
    'test_seller_9001@test.com',
    'auth0|test_9001',
    'Test',
    'Seller'
);

INSERT INTO sellers (user_id, total_revenue)
VALUES (9001, 0.00);
INSERT INTO categories (id, name, type) VALUES
(9001, 'AI', 'industry'),
(9002, 'Finance', 'industry'),
(9003, 'Utilities', 'use_case');

INSERT INTO programming_languages (id, name) VALUES
(9001, 'TestPython'),
(9002, 'TestJava'),
(9003, 'TestCpp');

INSERT INTO frameworks (id, name, type) VALUES
(9001, 'FastAPI', 'backend'),
(9002, 'Spring Boot', 'backend'),
(9003, 'PyTorch', 'ml_library');

INSERT INTO api_projects (id, seller_id,gateway_secret ,title, description, hosting_type, slug, status, created_at) VALUES
(9001, 9001,'fffffdddddddd' ,'Invoice OCR Engine', 'Extract text from PDF receipts accurately', 'HOSTED', 'test-ocr-engine', 'published', '2026-10-01 10:00:00'),
(9002, 9001, 'fffffddddddddfd','Global Currency Converter', 'Real-time currency conversion rates', 'EXTERNAL', 'test-currency-converter', 'published', '2026-10-02 10:00:00'),
(9003, 9001,'fffffdddddddddsafdsa' ,'Sentiment Analysis', 'Analyze customer reviews using NLP', 'HOSTED', 'test-sentiment-analysis', 'published', '2026-10-03 10:00:00'),
(9004, 9001,'fffffddddddddslakdf' ,'Pending OCR Tool', 'Waiting for admin code review', 'HOSTED', 'test-pending-ocr', 'pending_review', '2026-10-04 10:00:00'),
(9005, 9001,'fdsasfadsf51548sd4af' ,'Rejected API', 'Failed security review', 'EXTERNAL', 'test-rejected-api', 'rejected', '2026-10-05 10:00:00');

INSERT INTO api_categories (api_id, category_id) VALUES
(9001, 9001), (9001, 9003), -- OCR: AI + Utilities
(9002, 9002),               -- Currency: Finance
(9003, 9001),               -- Sentiment: AI
(9004, 9001),               -- Pending: AI
(9005, 9002);               -- Rejected: Finance

INSERT INTO api_languages (api_id, language_id) VALUES
(9001, 9001), (9001, 9003), -- OCR: TestPython + TestCpp
(9002, 9002),               -- Currency: TestJava
(9003, 9001),               -- Sentiment: TestPython
(9004, 9001),               -- Pending: TestPython
(9005, 9002);               -- Rejected: TestJava

INSERT INTO api_frameworks (api_id, framework_id) VALUES
(9001, 9001), (9001, 9003), -- OCR: FastAPI + PyTorch
(9002, 9002),               -- Currency: Spring Boot
(9003, 9001),               -- Sentiment: FastAPI
(9004, 9001),               -- Pending: FastAPI
(9005, 9002);               -- Rejected: Spring Boot

INSERT INTO subscription_plans (id, api_id, name, price, duration_days, is_active) VALUES
(9001, 9001, 'Basic', 10.00, 30, true),
(9002, 9001, 'Pro', 25.00, 30, true),
(9003, 9002, 'Enterprise', 50.00, 30, true),
(9004, 9002, 'Legacy', 5.00, 30, false),
(9005, 9003, 'Standard', 40.00, 30, true),
(9006, 9004, 'Basic', 10.00, 30, true),
(9007, 9005, 'Basic', 15.00, 30, true),
(9008, 9001, 'Enterprise', 100.00, 30, true);


INSERT INTO api_analytics
    (id, api_id, total_requests, successful_requests, failed_requests, average_latency_ms, last_updated_at) VALUES
(9001, 9001,  500,  480, 20, 120.50, '2026-11-18 09:00:00'),
(9002, 9002, 1200, 1176, 24,  45.00, '2026-11-19 12:00:00');
-- 9003 intentionally has no analytics row, to test NULLS_LAST