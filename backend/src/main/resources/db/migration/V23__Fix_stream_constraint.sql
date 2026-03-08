-- Fix stream constraint to allow multiple OFFLINE streams per user
-- but still prevent multiple LIVE streams

-- Drop the old constraint
ALTER TABLE streams DROP CONSTRAINT IF EXISTS unique_active_stream_per_user;

-- Add new partial unique index - only enforces uniqueness for LIVE streams
CREATE UNIQUE INDEX unique_live_stream_per_user
    ON streams(user_id)
    WHERE status = 'LIVE';
