package com.golive.backend.service;

import com.golive.backend.domain.payment.SubscriptionStatus;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.payment.CreatorEarningsResponse;
import com.golive.backend.repository.DonationRepository;
import com.golive.backend.repository.SubscriptionRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class CreatorEarningsService {

    private final UserRepository userRepository;
    private final DonationRepository donationRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional(readOnly = true)
    public CreatorEarningsResponse getCreatorEarnings(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Calculate donation earnings
        BigDecimal donationEarnings = donationRepository.calculateTotalEarnings(userId);

        // Calculate MRR (Monthly Recurring Revenue)
        BigDecimal mrr = subscriptionRepository.calculateMRR(userId);

        // Subscription earnings = MRR * months (simplified, in reality track actual payments)
        BigDecimal subscriptionEarnings = mrr;  // For now, just show MRR

        // Total donations count
        Long totalDonations = donationRepository.countByRecipientIdAndStatus(
                userId,
                com.golive.backend.domain.payment.DonationStatus.COMPLETED
        );

        // Average donation
        BigDecimal averageDonation = totalDonations > 0
                ? donationEarnings.divide(new BigDecimal(totalDonations), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Can request payout?
        boolean canRequestPayout = user.getAvailableBalance()
                .compareTo(user.getMinimumPayoutAmount()) >= 0;

        return CreatorEarningsResponse.builder()
                .totalEarnings(user.getTotalEarnings())
                .availableBalance(user.getAvailableBalance())
                .pendingBalance(user.getPendingBalance())
                .lifetimePayouts(user.getLifetimePayouts())
                .donationEarnings(donationEarnings)
                .subscriptionEarnings(subscriptionEarnings)
                .monthlyRecurringRevenue(mrr)
                .totalDonations(totalDonations)
                .averageDonation(averageDonation)
                .preferredPayoutMethod(user.getPayouts().toString())
                .minimumPayoutAmount(user.getMinimumPayoutAmount())
                .canRequestPayout(canRequestPayout)
                .build();
    }
}