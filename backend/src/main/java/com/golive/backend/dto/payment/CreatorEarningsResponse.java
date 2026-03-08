package com.golive.backend.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatorEarningsResponse {

    // Balance breakdown
    private BigDecimal totalEarnings;      // All-time earnings
    private BigDecimal availableBalance;   // Can withdraw now
    private BigDecimal pendingBalance;     // Pending donations/subscriptions
    private BigDecimal lifetimePayouts;    // Total withdrawn

    // Revenue breakdown
    private BigDecimal donationEarnings;   // From donations
    private BigDecimal subscriptionEarnings;  // From subscriptions (MRR * months)

    // Subscriber stats
    private Integer subscriberCount;
    private BigDecimal monthlyRecurringRevenue;  // MRR

    // Donation stats
    private Long totalDonations;
    private BigDecimal averageDonation;

    // Payout info
    private String preferredPayoutMethod;
    private BigDecimal minimumPayoutAmount;
    private Boolean canRequestPayout;  // availableBalance >= minimum
}