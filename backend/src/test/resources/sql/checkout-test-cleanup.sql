DELETE FROM processed_webhook_events
WHERE event_id LIKE 'evt_test_%'
   OR event_id LIKE 'evt_race_%'
   OR event_id LIKE 'evt_complete_%'
   OR event_id LIKE 'evt_unknown_%';

DELETE FROM payment_transactions WHERE buyer_id IN (9101, 9103, 9104);
DELETE FROM api_keys WHERE subscription_id IN (SELECT id FROM subscriptions WHERE buyer_id IN (9101, 9103, 9104));
DELETE FROM subscriptions WHERE buyer_id IN (9101, 9103, 9104);
DELETE FROM subscription_plans WHERE id IN (9101, 9102, 9103);
DELETE FROM api_projects WHERE id IN (9101, 9102);
DELETE FROM buyers WHERE user_id IN (9101, 9103, 9104);
DELETE FROM sellers WHERE user_id IN (9101, 9102);
DELETE FROM users WHERE id IN (9101, 9102, 9103, 9104);