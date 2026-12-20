ALTER TABLE subscriptions
    ADD COLUMN purchased_price NUMERIC(12, 2),
    ADD COLUMN duration_days INTEGER;

-- For older sessions, prefer the actual payment and granted dates. Pending
-- sessions without that history can only be backfilled from the current plan.
UPDATE subscriptions s
SET purchased_price = COALESCE((
        SELECT t.amount FROM payment_transactions t
        WHERE t.subscription_id = s.id AND t.status = 'COMPLETED'
        ORDER BY t.id DESC LIMIT 1
    ), p.price),
    duration_days = CASE WHEN s.end_date > s.start_date
        THEN GREATEST(1, ROUND(EXTRACT(EPOCH FROM (s.end_date - s.start_date)) / 86400)::INTEGER)
        ELSE p.duration_days END
FROM subscription_plans p
WHERE p.id = s.plan_id;
