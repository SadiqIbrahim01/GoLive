-- Create donation types enum
CREATE TYPE donation_type AS ENUM ('CRYPTO', 'STRIPE', 'PAYPAL');
CREATE TYPE donation_status AS ENUM ('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED');
CREATE TYPE crypto_currency AS ENUM ('USDC', 'USDT', 'ETH', 'SOL', 'BTC', 'MATIC');

-- Create donations table
CREATE TABLE donations (
                           id BIGSERIAL PRIMARY KEY,

    -- Who gave to whom
                           donor_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
                           recipient_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                           stream_id BIGINT REFERENCES streams(id) ON DELETE SET NULL,

    -- Payment details
                           type donation_type NOT NULL,
                           status donation_status NOT NULL DEFAULT 'PENDING',

    -- Amount (stored in unit - cents for fiat, wei for crypto)
                           amount DECIMAL(20, 2) NOT NULL,
                           currency VARCHAR(10) NOT NULL, -- 'USD', 'USDC', 'ETH', etc.

    -- Crypto-specific fields
                           crypto_currency crypto_currency,
                           transaction_hash VARCHAR(200), -- Blockchain tx hash
                           from_address VARCHAR(200),
                           to_address VARCHAR(200),
                           chain VARCHAR(50), -- 'ethereum', 'polygon', 'solana'

    -- Stripe-specific fields
                           stripe_payment_intent_id VARCHAR(200),
                           stripe_charge_id VARCHAR(200),

    -- Fee calculation (platform takes 2-5%)
                           platform_fee_percentage DECIMAL(5, 2) NOT NULL DEFAULT 5.00,
                           platform_fee_amount DECIMAL(20, 2) NOT NULL,
                           creator_amount DECIMAL(20, 2) NOT NULL,

    -- Optional message from donor
                           message TEXT,
                           is_anonymous BOOLEAN DEFAULT FALSE,

    -- Timestamps
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           completed_at TIMESTAMP,

    -- Constraints
                           CONSTRAINT positive_amount CHECK (amount > 0),
                           CONSTRAINT valid_fee_percentage CHECK (platform_fee_percentage >= 0 AND platform_fee_percentage <= 100)
);

-- Indexes for fast queries
CREATE INDEX idx_donations_donor ON donations(donor_id, created_at DESC);
CREATE INDEX idx_donations_recipient ON donations(recipient_id, created_at DESC);
CREATE INDEX idx_donations_stream ON donations(stream_id);
CREATE INDEX idx_donations_status ON donations(status);
CREATE INDEX idx_donations_type ON donations(type);
CREATE INDEX idx_donations_tx_hash ON donations(transaction_hash) WHERE transaction_hash IS NOT NULL;
CREATE INDEX idx_donations_stripe_intent ON donations(stripe_payment_intent_id) WHERE stripe_payment_intent_id IS NOT NULL;