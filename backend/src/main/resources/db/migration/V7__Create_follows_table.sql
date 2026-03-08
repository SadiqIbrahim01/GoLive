-- Create follows table for follower/following relationships
CREATE TABLE follows (
                         id BIGSERIAL PRIMARY KEY,
                         follower_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                         following_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Prevent following yourself
                         CONSTRAINT no_self_follow CHECK (follower_id != following_id),

    -- Prevent duplicate follows
    CONSTRAINT unique_follow UNIQUE (follower_id, following_id)
);

-- Indexes for fast queries
CREATE INDEX idx_follows_follower ON follows(follower_id);
CREATE INDEX idx_follows_following ON follows(following_id);
CREATE INDEX idx_follows_created_at ON follows(created_at DESC);

-- Add follower/following counts to users table
ALTER TABLE users ADD COLUMN follower_count INTEGER DEFAULT 0;
ALTER TABLE users ADD COLUMN following_count INTEGER DEFAULT 0;

CREATE INDEX idx_users_follower_count ON users(follower_count DESC);