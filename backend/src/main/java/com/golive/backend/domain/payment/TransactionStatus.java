package com.golive.backend.domain.payment;

public enum TransactionStatus {
    PENDING,
    PROCESSING,
    SUCCEEDED,
    FAILED,
    CANCELED,
    REFUNDED
}