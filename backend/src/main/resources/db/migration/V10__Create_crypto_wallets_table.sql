-- Create crypto wallets table
CREATE TABLE crypto_wallets (
                                id BIGSERIAL PRIMARY KEY,
                                user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                chain VARCHAR(50) NOT NULL,
                                address VARCHAR(200) NOT NULL,
                                is_primary BOOLEAN DEFAULT FALSE,
                                verified BOOLEAN DEFAULT FALSE,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMP,

    -- Ensure unique wallet address per chain
                                CONSTRAINT unique_wallet_address UNIQUE (chain, address)
);

-- Indexes for fast queries
CREATE INDEX idx_crypto_wallets_user_id ON crypto_wallets(user_id);
CREATE INDEX idx_crypto_wallets_address ON crypto_wallets(address);
CREATE INDEX idx_crypto_wallets_chain ON crypto_wallets(chain);

-- Partial unique index for primary wallets (allows only one primary per user per chain)
CREATE UNIQUE INDEX idx_crypto_wallets_primary_unique
    ON crypto_wallets(user_id, chain)
    WHERE is_primary = true;