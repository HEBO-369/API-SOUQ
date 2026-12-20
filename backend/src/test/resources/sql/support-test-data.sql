INSERT INTO users (id, username, email, password, role) VALUES
(9201, 'support_seller',       'support.seller@test.local',       'hashed', 'USER'),
(9202, 'support_buyer',        'support.buyer@test.local',        'hashed', 'USER'),
(9203, 'support_empty_buyer',  'support.empty.buyer@test.local',  'hashed', 'USER');

INSERT INTO sellers (user_id, total_revenue) VALUES
(9201, 0.00);

INSERT INTO buyers (user_id) VALUES
(9202),
(9203);

INSERT INTO api_projects (id, seller_id, title, slug, hosting_type, status, gateway_secret) VALUES
(9201, 9201, 'Support Test API',   'support-test-api',   'HOSTED', 'PUBLISHED', 'gw_secret_support_9201'),
(9202, 9201, 'Second Support API', 'second-support-api', 'HOSTED', 'PUBLISHED', 'gw_secret_support_9202');

INSERT INTO support_tickets (id, user_id, api_id, admin_id, category, subject, message, admin_response, status, created_at, resolved_at) VALUES
(9201, 9201, 9201, NULL, 'BUG',      'Seller older ticket',  'Older message',  NULL,          'OPEN',        '2026-01-01 10:00:00', NULL),
(9202, 9201, 9202, NULL, 'BILLING',  'Seller newer ticket',  'Newer message',  'We fixed it', 'RESOLVED',    '2026-02-01 10:00:00', '2026-02-02 10:00:00'),
(9203, 9202, 9201, NULL, 'QUESTION', 'Buyer only ticket',    'Buyer message',  NULL,          'IN_PROGRESS', '2026-03-01 10:00:00', NULL);
