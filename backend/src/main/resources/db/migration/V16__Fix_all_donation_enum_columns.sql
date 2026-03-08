-- Fix all remaining enum columns in donations table
-- Convert donation_status and donation_type to VARCHAR

ALTER TABLE donations
ALTER COLUMN status TYPE VARCHAR(20);

ALTER TABLE donations
ALTER COLUMN type TYPE VARCHAR(20);