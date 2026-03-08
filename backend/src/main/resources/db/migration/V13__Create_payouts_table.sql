-- Create payout status enum
CREATE TYPE payout_status AS ENUM ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELED');
CREATE TYPE payout_method AS ENUM ('CRYPTO_WALLET', 'BANK_TRANSFER', 'PAYPAL');

-- Create payouts table
CREATE TABLE payouts (
                         id BIGSERIAL PRIMARY KEY,

    -- Creator requesting payout
                         user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- Payout details
                         amount DECIMAL(20, 2) NOT NULL,
                         currency VARCHAR(10) NOT NULL DEFAULT 'USD',
                         status payout_status NOT NULL DEFAULT 'PENDING',
                         method payout_method NOT NULL,

    -- Crypto-specific
                         crypto_wallet_address VARCHAR(200),
                         crypto_chain VARCHAR(50),
                         crypto_tx_hash VARCHAR(200),

    -- Stripe/Bank-specific
                         stripe_payout_id VARCHAR(200),
                         bank_account_last4 VARCHAR(4),

    -- PayPal-specific
                         paypal_email VARCHAR(255),
                         paypal_transaction_id VARCHAR(200),

    -- Processing
                         requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         processed_at TIMESTAMP,
                         completed_at TIMESTAMP,
                         failed_reason TEXT,

    -- Admin notes
                         admin_notes TEXT,
                         processed_by BIGINT REFERENCES users(id),

    -- Constraints
                         CONSTRAINT positive_payout_amount CHECK (amount >= 50.00), -- Minimum $50 payout
                         CONSTRAINT valid_crypto_payout CHECK (
                             method != 'CRYPTO_WALLET' OR
                             (crypto_wallet_address IS NOT NULL AND crypto_chain IS NOT NULL)
)
    );

-- Indexes
CREATE INDEX idx_payouts_status ON payouts(status, requested_at);
CREATE INDEX idx_payouts_pending ON payouts(status, requested_at)
    WHERE status = 'PENDING';