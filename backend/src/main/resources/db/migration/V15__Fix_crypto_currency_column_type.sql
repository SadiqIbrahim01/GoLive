-- Fix crypto_currency column type issue
-- Change from PostgreSQL enum to VARCHAR to work with Hibernate

ALTER TABLE donations
ALTER COLUMN crypto_currency TYPE VARCHAR(10);

-- No need to drop the enum type as it might be used elsewhere
-- But if you want to clean it up:
-- DROP TYPE IF EXISTS crypto_currency CASCADE;