package com.golive.backend.domain.payment;

public enum SubscriptionStatus {
    TRIAL,           // Free trial period (30 days)
    ACTIVE,          // Paid and active
    CANCELED,        // Canceled by user (access until period end)
    EXPIRED,         // Period ended, no renewal
    PAYMENT_FAILED   // Payment method failed
}