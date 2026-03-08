package com.golive.backend.domain.payment;

public enum PayoutStatus {
    PENDING,      // Creator requested, awaiting admin review
    PROCESSING,   // Admin approved, processing payment
    COMPLETED,    // Successfully paid out
    FAILED,       // Payout failed (invalid wallet, bank details, etc.)
    CANCELED      // Canceled by admin or creator
}