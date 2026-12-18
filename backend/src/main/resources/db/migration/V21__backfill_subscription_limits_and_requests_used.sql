-- Snapshot the plan limits into existing subscriptions .
UPDATE subscriptions s
SET request_limit = p.request_limit,
    rate_limit_per_minute = p.rate_limit_per_minute
FROM subscription_plans p
WHERE p.id = s.plan_id
  AND s.request_limit IS NULL
  AND s.rate_limit_per_minute IS NULL;

-- requests_used must count successful (2xx) responses only
UPDATE subscriptions s
SET requests_used = COALESCE((
    SELECT COUNT(*)
    FROM api_request_logs l
    WHERE l.subscription_id = s.id
      AND l.status_code BETWEEN 200 AND 299
), 0);
