package com.golive.backend.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayoutResponse {

    private Long id;
    private String username;
    private BigDecimal amount;
    private String currency;
    private String status;  // 'PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELED'
    private String method;  // 'CRYPTO_WALLET', 'BANK_TRANSFER', 'PAYPAL'

    // Crypto details
    private String cryptoWalletAddress;
    private String cryptoChain;
    private String cryptoTxHash;

    // Bank details
    private String bankAccountLast4;

    // PayPal details
    private String paypalEmail;

    // Status tracking
    private LocalDateTime requestedAt;
    private LocalDateTime processedAt;
    private LocalDateTime completedAt;
    private String failedReason;

    // Admin info
    private String processedByUsername;
    private String adminNotes;
}