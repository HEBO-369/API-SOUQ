INSERT INTO users (id, username, email, password, role) VALUES
(9201, 'stripe_seller_pending',       'stripe.pending@test.local',       'hashed', 'USER'),
(9202, 'stripe_seller_active',        'stripe.active@test.local',        'hashed', 'USER'),
(9203, 'stripe_seller_not_connected', 'stripe.notconnected@test.local',  'hashed', 'USER'),
(9204, 'stripe_seller_not_connected2','stripe.notconnected2@test.local', 'hashed', 'USER');

INSERT INTO sellers (user_id, total_revenue, stripe_account_id, transfers_enabled) VALUES
(9201, 0.00, 'acct_test_pending_9201', FALSE),
(9202, 0.00, 'acct_test_active_9202',  TRUE),
(9203, 0.00, NULL,                     FALSE),
(9204, 0.00, NULL,                     FALSE);
