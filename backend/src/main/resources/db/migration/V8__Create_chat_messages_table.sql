-- Create chat messages table
CREATE TABLE chat_messages (
                               id BIGSERIAL PRIMARY KEY,
                               stream_id BIGINT NOT NULL REFERENCES streams(id) ON DELETE CASCADE,
                               user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                               message TEXT NOT NULL,
                               is_deleted BOOLEAN DEFAULT FALSE,
                               deleted_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
                               deleted_at TIMESTAMP,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for fast queries
CREATE INDEX idx_chat_stream_id ON chat_messages(stream_id, created_at DESC);
CREATE INDEX idx_chat_user_id ON chat_messages(user_id);
CREATE INDEX idx_chat_created_at ON chat_messages(created_at DESC);

-- Partial index for active messages only
CREATE INDEX idx_active_chat_messages ON chat_messages(stream_id, created_at DESC)
    WHERE is_deleted = FALSE;