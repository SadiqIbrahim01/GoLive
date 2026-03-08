package com.golive.backend.domain.payment;

public enum CryptoCurrency {
    USDC("USD Coin", "USDC", 6),           // Stablecoin (most common)
    USDT("Tether", "USDT", 6),             // Stablecoin
    ETH("Ethereum", "ETH", 18),            // Native token
    SOL("Solana", "SOL", 9),               // Native token
    BTC("Bitcoin", "BTC", 8),              // Native token
    MATIC("Polygon", "MATIC", 18);         // Native token

    private final String fullName;
    private final String symbol;
    private final int decimals;  // For conversion (wei, lamports, etc.)

    CryptoCurrency(String fullName, String symbol, int decimals) {
        this.fullName = fullName;
        this.symbol = symbol;
        this.decimals = decimals;
    }

    public String getFullName() {
        return fullName;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getDecimals() {
        return decimals;
    }
}