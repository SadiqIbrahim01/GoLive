-- Create streams table for livestream management
CREATE TABLE streams (
                         id BIGSERIAL PRIMARY KEY,

    -- Stream ownership
                         user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- Stream key (secret, for RTMP authentication)
                         stream_key VARCHAR(255) NOT NULL UNIQUE,

    -- Stream metadata
                         title VARCHAR(200) NOT NULL,
                         description VARCHAR(2000),
                         category_id BIGINT REFERENCES categories(id) ON DELETE SET NULL,

    -- Stream status
                         status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',

    -- Media URLs
                         thumbnail_url VARCHAR(255),
                         playback_url VARCHAR(255),

    -- Analytics
                         viewer_count INTEGER DEFAULT 0,
                         peak_viewer_count INTEGER DEFAULT 0,
                         total_views INTEGER DEFAULT 0,

    -- VOD settings
                         is_recorded BOOLEAN DEFAULT TRUE,
                         vod_url VARCHAR(255),
                         vod_retention_days INTEGER DEFAULT 30,

    -- Timestamps
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP,
                         started_at TIMESTAMP,
                         ended_at TIMESTAMP,

    -- Ensure one active stream per user
                         CONSTRAINT unique_active_stream_per_user UNIQUE (user_id, status)
);

-- Indexes for fast queries
CREATE INDEX idx_stream_user_id ON streams(user_id);
CREATE INDEX idx_stream_key ON streams(stream_key);
CREATE INDEX idx_stream_status ON streams(status);
CREATE INDEX idx_stream_category_id ON streams(category_id);
CREATE INDEX idx_stream_started_at ON streams(started_at DESC);
CREATE INDEX idx_stream_viewer_count ON streams(viewer_count DESC);

-- Partial index for active streams only (better performance)
CREATE INDEX idx_active_streams ON streams(status, started_at DESC) WHERE status = 'LIVE';