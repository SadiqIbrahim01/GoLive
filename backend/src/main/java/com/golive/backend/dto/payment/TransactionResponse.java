package com.golive.backend.dto.payment;

import com.golive.backend.domain.payment.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private String paymentIntentId;
    private String type;
    private String status;
    private Double amount;
    private String currency;
    private String description;
    private Boolean refunded;
    private Double refundAmount;
    private String failureReason;
    private LocalDateTime createdAt;

    public static TransactionResponse fromTransaction(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .paymentIntentId(transaction.getStripePaymentIntentId())
                .type(transaction.getType().name())
                .status(transaction.getStatus().name())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .description(transaction.getDescription())
                .refunded(transaction.getRefunded())
                .refundAmount(transaction.getRefundAmount())
                .failureReason(transaction.getFailureReason())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}