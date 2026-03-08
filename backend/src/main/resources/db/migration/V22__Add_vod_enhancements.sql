-- Add VOD enhancements to streams table

-- Add soft delete timestamp
ALTER TABLE streams ADD COLUMN deleted_at TIMESTAMP;

-- Add thumbnail URLs storage (JSON array)
ALTER TABLE streams ADD COLUMN thumbnail_urls TEXT;

-- Add duration in seconds
ALTER TABLE streams ADD COLUMN duration_seconds INTEGER;

-- Add file size in bytes
ALTER TABLE streams ADD COLUMN file_size_bytes BIGINT;

-- Add recorded file path (for cleanup jobs)
ALTER TABLE streams ADD COLUMN recording_path VARCHAR(500);

-- Index for cleanup queries (find deleted VODs older than 7 days)
CREATE INDEX idx_streams_deleted_at ON streams(deleted_at) WHERE deleted_at IS NOT NULL;

-- Index for retention policy enforcement (find old VODs to delete)
CREATE INDEX idx_streams_ended_at_recorded ON streams(ended_at, is_recorded)
    WHERE is_recorded = TRUE AND status = 'ARCHIVED';

-- Comment for documentation
COMMENT ON COLUMN streams.deleted_at IS 'Soft delete timestamp - VOD marked for deletion but files still exist for 7-day grace period';
COMMENT ON COLUMN streams.thumbnail_urls IS 'JSON array of thumbnail URLs: ["url1", "url2", "url3"]';
COMMENT ON COLUMN streams.duration_seconds IS 'Total duration of recorded stream in seconds';
COMMENT ON COLUMN streams.file_size_bytes IS 'Size of recorded file in bytes';
COMMENT ON COLUMN streams.recording_path IS 'File system path to recording (for cleanup)';