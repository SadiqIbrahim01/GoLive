-- Create stream views table for detailed analytics
CREATE TABLE stream_views (
                              id BIGSERIAL PRIMARY KEY,
                              stream_id BIGINT NOT NULL REFERENCES streams(id) ON DELETE CASCADE,
                              user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,

    -- View tracking
                              started_watching_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              stopped_watching_at TIMESTAMP,
                              watch_duration_seconds INTEGER DEFAULT 0,

    -- Viewer info
                              ip_address VARCHAR(45),
                              user_agent TEXT,

    -- For analytics queries
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for analytics queries
CREATE INDEX idx_stream_views_stream_id ON stream_views(stream_id);
CREATE INDEX idx_stream_views_user_id ON stream_views(user_id);
CREATE INDEX idx_stream_views_created_at ON stream_views(created_at);

-- Index for concurrent viewer count queries
CREATE INDEX idx_active_viewers ON stream_views(stream_id, started_watching_at, stopped_watching_at)
    WHERE stopped_watching_at IS NULL;