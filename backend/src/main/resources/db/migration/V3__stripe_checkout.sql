-- All mapping examples are from my trial to a full checkout flow through cmd (all details in T0 )
-- 1. Seller Stripe Connect fields (acct_.... and onboarding status)
ALTER TABLE sellers
    ADD COLUMN IF NOT EXISTS stripe_account_id VARCHAR(255),
    ADD COLUMN IF NOT EXISTS transfers_enabled BOOLEAN NOT NULL DEFAULT FALSE;

-- 2. Link subscription to Stripe Checkout Session (response -> id: "cs_test_...")
ALTER TABLE subscriptions
    ADD COLUMN IF NOT EXISTS stripe_checkout_session_id VARCHAR(255);

-- Default existing NULL statuses to PENDING before enforcing NOT NULL
UPDATE subscriptions
SET status = 'PENDING'
WHERE status IS NULL;

ALTER TABLE subscriptions
    ALTER COLUMN status SET DEFAULT 'PENDING',
    ALTER COLUMN status SET NOT NULL;

-- One subscription per Stripe Checkout Session
CREATE UNIQUE INDEX IF NOT EXISTS uq_subscriptions_stripe_session_id
    ON subscriptions (stripe_checkout_session_id)
    WHERE stripe_checkout_session_id IS NOT NULL;

-- Prevent two ACTIVE subscriptions for the same Buyer and API
CREATE UNIQUE INDEX IF NOT EXISTS uq_subscriptions_active_buyer_api
    ON subscriptions (buyer_id, api_id)
    WHERE status = 'ACTIVE';

-- Indexes for scheduled cleanup job (T9)
CREATE INDEX IF NOT EXISTS idx_subscriptions_pending_created
    ON subscriptions (created_at)
    WHERE status = 'PENDING';

CREATE INDEX IF NOT EXISTS idx_subscriptions_active_end_date
    ON subscriptions (end_date)
    WHERE status = 'ACTIVE';

-- 3. Webhook idempotency (webhook -> id: "evt_...", type: "checkout.session.completed")
CREATE TABLE IF NOT EXISTS processed_webhook_events (
    event_id VARCHAR(255) PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. One payment row per Stripe PaymentIntent (webhook -> data.object.payment_intent: "pi_...")
CREATE UNIQUE INDEX IF NOT EXISTS uq_payment_transactions_external_ref
    ON payment_transactions (external_reference)
    WHERE external_reference IS NOT NULL;