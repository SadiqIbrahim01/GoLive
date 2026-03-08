-- Add earnings tracking to users table
ALTER TABLE users ADD COLUMN IF NOT EXISTS total_earnings DECIMAL(20, 2) DEFAULT 0.00;
ALTER TABLE users ADD COLUMN IF NOT EXISTS available_balance DECIMAL(20, 2) DEFAULT 0.00;
ALTER TABLE users ADD COLUMN IF NOT EXISTS pending_balance DECIMAL(20, 2) DEFAULT 0.00;
ALTER TABLE users ADD COLUMN IF NOT EXISTS lifetime_payouts DECIMAL(20, 2) DEFAULT 0.00;

-- Add subscriber count
ALTER TABLE users ADD COLUMN IF NOT EXISTS subscriber_count INTEGER DEFAULT 0;

-- Add crypto preferences (store as VARCHAR to avoid enum dependency)
ALTER TABLE users ADD COLUMN IF NOT EXISTS preferred_payout_method VARCHAR(50);
ALTER TABLE users ADD COLUMN IF NOT EXISTS minimum_payout_amount DECIMAL(10, 2) DEFAULT 50.00;

-- Add constraints (only if columns were just added)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'positive_balance'
    ) THEN
ALTER TABLE users ADD CONSTRAINT positive_balance CHECK (available_balance >= 0);
END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'positive_earnings'
    ) THEN
ALTER TABLE users ADD CONSTRAINT positive_earnings CHECK (total_earnings >= 0);
END IF;
END $$;

-- Index for creators with balance
CREATE INDEX IF NOT EXISTS idx_users_balance
    ON users(available_balance DESC)
    WHERE available_balance > 0;