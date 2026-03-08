package com.golive.backend.domain.payment;

public enum DonationStatus {
    PENDING,      // Awaiting blockchain confirmation or Stripe webhook
    COMPLETED,    // Transaction confirmed
    FAILED,       // Transaction failed (insufficient funds, rejected)
    REFUNDED      // Refunded to donor
}