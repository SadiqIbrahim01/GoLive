package com.golive.backend.domain.payment;

public enum PayoutMethod {
    CRYPTO_WALLET,   // Pay to crypto wallet address
    BANK_TRANSFER,   // Traditional bank transfer via Stripe
    PAYPAL           // PayPal payout
}