-- Create transactions table for payment audit trail
CREATE TABLE transactions (
                              id BIGSERIAL PRIMARY KEY,
                              stripe_payment_intent_id VARCHAR(255) UNIQUE,
                              stripe_charge_id VARCHAR(255),
                              user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                              type VARCHAR(50) NOT NULL,
                              status VARCHAR(50) NOT NULL,
                              amount DOUBLE PRECISION NOT NULL,
                              currency VARCHAR(3) NOT NULL DEFAULT 'usd',
                              description VARCHAR(500),
                              failure_reason VARCHAR(500),
                              refunded BOOLEAN DEFAULT FALSE,
                              refund_amount DOUBLE PRECISION,
                              metadata TEXT,
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_stripe_payment_intent_id ON transactions(stripe_payment_intent_id);
CREATE INDEX idx_transactions_type ON transactions(type);
CREATE INDEX idx_transactions_status ON transactions(status);
CREATE INDEX idx_transactions_created_at ON transactions(created_at DESC);