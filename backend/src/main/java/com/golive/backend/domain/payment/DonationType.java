package com.golive.backend.domain.payment;

public enum DonationType {
    CRYPTO,      // Crypto wallet donation
    STRIPE,      // Credit/debit card via Stripe
    PAYPAL       // PayPal donation
}