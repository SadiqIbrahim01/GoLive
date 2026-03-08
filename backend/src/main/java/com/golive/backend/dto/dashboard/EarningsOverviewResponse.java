package com.golive.backend.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarningsOverviewResponse {

    private BigDecimal totalEarnings;
    private BigDecimal availableBalance;
    private BigDecimal pendingBalance;
    private BigDecimal lifetimePayouts;

    private Long totalDonations;
    private BigDecimal averageDonation;
    private BigDecimal largestDonation;

    private Long pendingPayoutsCount;
    private BigDecimal pendingPayoutsAmount;

    private Long completedPayoutsCount;
}