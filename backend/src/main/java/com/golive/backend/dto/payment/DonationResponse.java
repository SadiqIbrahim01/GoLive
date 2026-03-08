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
public class DonationResponse {

    private Long id;
    private String donorUsername;  // null if anonymous
    private String recipientUsername;
    private String streamTitle;  // null if not during a stream
    private String type;  // 'CRYPTO', 'STRIPE'
    private String status;  // 'PENDING', 'COMPLETED', 'FAILED'
    private BigDecimal amount;
    private String currency;
    private String cryptoCurrency;
    private String transactionHash;
    private BigDecimal platformFeeAmount;
    private BigDecimal creatorAmount;
    private String message;
    private Boolean isAnonymous;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}