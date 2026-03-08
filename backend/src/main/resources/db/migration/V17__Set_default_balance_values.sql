
UPDATE users
SET
    available_balance = 0.00
WHERE available_balance IS NULL;

UPDATE users
SET
    pending_balance = 0.00
WHERE pending_balance IS NULL;

UPDATE users
SET
    total_earnings = 0.00
WHERE total_earnings IS NULL;

UPDATE users
SET
    lifetime_payouts = 0.00
WHERE lifetime_payouts IS NULL;

UPDATE users
SET
    minimum_payout_amount = 50.00
WHERE minimum_payout_amount IS NULL;

ALTER TABLE users
    ALTER COLUMN available_balance SET DEFAULT 0.00,
ALTER COLUMN pending_balance SET DEFAULT 0.00,
ALTER COLUMN total_earnings SET DEFAULT 0.00,
ALTER COLUMN lifetime_payouts SET DEFAULT 0.00,
ALTER COLUMN minimum_payout_amount SET DEFAULT 50.00;