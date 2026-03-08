-- Create subscription tiers enum
CREATE TYPE subscription_tier AS ENUM ('SUPPORTER', 'PREMIUM', 'VIP');
CREATE TYPE subscription_status AS ENUM ('TRIAL', 'ACTIVE', 'CANCELED', 'EXPIRED', 'PAYMENT_FAILED');
CREATE TYPE payment_method AS ENUM ('CRYPTO', 'STRIPE');

-- Create subscriptions table
CREATE TABLE subscriptions (
                               id BIGSERIAL PRIMARY KEY,

    -- Subscriber and creator
                               subscriber_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                               creator_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- Subscription details
                               tier subscription_tier NOT NULL,
                               status subscription_status NOT NULL DEFAULT 'TRIAL',
                               payment_method payment_method NOT NULL,

    -- Pricing
                               price_amount DECIMAL(10, 2) NOT NULL, -- $2.99, $4.99, $9.99
                               price_currency VARCHAR(10) NOT NULL DEFAULT 'USD',

    -- Trial tracking
                               trial_start_date TIMESTAMP,
                               trial_end_date TIMESTAMP,

    -- Subscription period
                               current_period_start TIMESTAMP NOT NULL,
                               current_period_end TIMESTAMP NOT NULL,

    -- Stripe-specific
                               stripe_subscription_id VARCHAR(200),
                               stripe_customer_id VARCHAR(200),

    -- Crypto-specific (manual renewal)
                               crypto_wallet_id BIGINT REFERENCES crypto_wallets(id),
                               last_crypto_payment_tx VARCHAR(200),

    -- Cancellation
                               cancel_at_period_end BOOLEAN DEFAULT FALSE,
                               canceled_at TIMESTAMP,

    -- Timestamps
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP,

    -- Constraints
                               CONSTRAINT one_subscription_per_creator UNIQUE (subscriber_id, creator_id),
                               CONSTRAINT valid_price CHECK (price_amount > 0)
);

-- Indexes
CREATE INDEX idx_subscriptions_subscriber ON subscriptions(subscriber_id);
CREATE INDEX idx_subscriptions_creator ON subscriptions(creator_id, status);
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
CREATE INDEX idx_subscriptions_period_end ON subscriptions(current_period_end)
    WHERE status IN ('TRIAL', 'ACTIVE');
CREATE INDEX idx_subscriptions_stripe ON subscriptions(stripe_subscription_id)
    WHERE stripe_subscription_id IS NOT NULL;