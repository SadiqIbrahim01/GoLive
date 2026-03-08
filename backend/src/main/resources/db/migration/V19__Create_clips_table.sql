-- Create clips table
CREATE TABLE clips (
                       id BIGSERIAL PRIMARY KEY,
                       stream_id BIGINT NOT NULL REFERENCES streams(id) ON DELETE CASCADE,
                       user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                       title VARCHAR(200) NOT NULL,
                       description VARCHAR(1000),
                       start_time INTEGER NOT NULL,
                       duration INTEGER NOT NULL CHECK (duration > 0 AND duration <= 60),
                       clip_url VARCHAR(500),
                       thumbnail_url VARCHAR(500),
                       status VARCHAR(20) NOT NULL CHECK (status IN ('PROCESSING', 'READY', 'FAILED')),
                       view_count INTEGER NOT NULL DEFAULT 0,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_clips_stream_id ON clips(stream_id);
CREATE INDEX idx_clips_user_id ON clips(user_id);
CREATE INDEX idx_clips_status ON clips(status);
CREATE INDEX idx_clips_created_at ON clips(created_at);
CREATE INDEX idx_clips_view_count ON clips(view_count);
CREATE INDEX idx_clips_ready ON clips(status, created_at) WHERE status = 'READY';