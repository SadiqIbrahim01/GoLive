package com.golive.backend.domain.subscription;

public enum SubscriptionStatus {
    ACTIVE,           // Currently active subscription
    CANCELED,         // User canceled, but still active until period end
    EXPIRED,          // Subscription period ended
    PAYMENT_FAILED    // Payment failed, requires action
}