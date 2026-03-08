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
public class SubscriptionResponse {

    private Long id;
    private String subscriberUsername;
    private String creatorUsername;
    private String tier;  // 'SUPPORTER', 'PREMIUM', 'VIP'
    private String tierDisplayName;
    private String tierBenefits;
    private String status;  // 'TRIAL', 'ACTIVE', 'CANCELED', 'EXPIRED'
    private String paymentMethod;
    private BigDecimal priceAmount;
    private String priceCurrency;

    // Trial info
    private Boolean isOnTrial;
    private LocalDateTime trialStartDate;
    private LocalDateTime trialEndDate;
    private Integer daysLeftInTrial;

    // Period info
    private LocalDateTime currentPeriodStart;
    private LocalDateTime currentPeriodEnd;
    private Integer daysLeftInPeriod;

    // Cancellation info
    private Boolean cancelAtPeriodEnd;
    private LocalDateTime canceledAt;

    private LocalDateTime createdAt;
}