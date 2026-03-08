package com.golive.backend.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonationStatsResponse {

    private Long totalDonations;
    private BigDecimal totalAmount;
    private BigDecimal averageDonation;
    private BigDecimal largestDonation;

    // Top donors
    private List<TopDonor> topDonors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopDonor {
        private String username;
        private BigDecimal totalDonated;
        private Long donationCount;
    }
}