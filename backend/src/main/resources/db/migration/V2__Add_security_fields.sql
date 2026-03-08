-- Add email verification fields
ALTER TABLE users ADD COLUMN email_verification_token VARCHAR(255);
ALTER TABLE users ADD COLUMN email_verification_token_expires_at TIMESTAMP;

-- Add password reset fields
ALTER TABLE users ADD COLUMN password_reset_token VARCHAR(255);
ALTER TABLE users ADD COLUMN password_reset_token_expires_at TIMESTAMP;

-- Add refresh token field
ALTER TABLE users ADD COLUMN refresh_token VARCHAR(500);
ALTER TABLE users ADD COLUMN refresh_token_expires_at TIMESTAMP;

-- Add account lockout fields for security
ALTER TABLE users ADD COLUMN failed_login_attempts INTEGER DEFAULT 0;
ALTER TABLE users ADD COLUMN account_locked_until TIMESTAMP;

-- Add deletion timestamp for soft delete
ALTER TABLE users ADD COLUMN deleted_at TIMESTAMP;

-- Create index for email verification token lookups
CREATE INDEX idx_email_verification_token ON users(email_verification_token);
CREATE INDEX idx_password_reset_token ON users(password_reset_token);
CREATE INDEX idx_refresh_token ON users(refresh_token);