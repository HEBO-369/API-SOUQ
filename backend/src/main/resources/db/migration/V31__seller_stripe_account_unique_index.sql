-- One Stripe account per seller
CREATE UNIQUE INDEX IF NOT EXISTS uq_sellers_stripe_account_id ON sellers (stripe_account_id) WHERE stripe_account_id IS NOT NULL;
