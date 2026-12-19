DELETE FROM processed_webhook_events WHERE event_id LIKE 'evt_acct_%';
DELETE FROM sellers WHERE user_id IN (9201, 9202, 9203, 9204);
DELETE FROM users WHERE id IN (9201, 9202, 9203, 9204);
