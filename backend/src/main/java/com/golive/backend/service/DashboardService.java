package com.golive.backend.service;

import com.golive.backend.domain.payment.DonationStatus;
import com.golive.backend.domain.payment.PayoutStatus;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.dashboard.EarningsOverviewResponse;
import com.golive.backend.dto.dashboard.RevenueAnalyticsResponse;
import com.golive.backend.dto.payment.DonationResponse;
import com.golive.backend.dto.payment.PayoutResponse;
import com.golive.backend.exception.ResourceNotFoundException;
import com.golive.backend.repository.DonationRepository;
import com.golive.backend.repository.PayoutRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final DonationRepository donationRepository;
    private final PayoutRepository payoutRepository;
    private final DonationService donationService;
    private final PayoutService payoutService;

    @Transactional(readOnly = true)
    public EarningsOverviewResponse getEarningsOverview(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BigDecimal totalEarnings = donationRepository.calculateTotalEarnings(userId);
        long totalDonations = donationRepository.countByRecipientIdAndStatus(userId, DonationStatus.COMPLETED);

        BigDecimal averageDonation = totalDonations > 0
                ? totalEarnings.divide(new BigDecimal(totalDonations), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal largestDonation = donationRepository.findLargestDonation(userId);

        long pendingPayoutsCount = payoutRepository.countByUserIdAndStatus(userId, PayoutStatus.PENDING);
        BigDecimal pendingPayoutsAmount = payoutRepository
                .calculatePendingPayoutsAmount(userId);

        long completedPayoutsCount = payoutRepository.countByUserIdAndStatus(userId, PayoutStatus.COMPLETED);

        return EarningsOverviewResponse.builder()
                .totalEarnings(user.getTotalEarnings())
                .availableBalance(user.getAvailableBalance())
                .pendingBalance(user.getPendingBalance())
                .lifetimePayouts(user.getLifetimePayouts())
                .totalDonations(totalDonations)
                .averageDonation(averageDonation)
                .largestDonation(largestDonation != null ? largestDonation : BigDecimal.ZERO)
                .pendingPayoutsCount(pendingPayoutsCount)
                .pendingPayoutsAmount(pendingPayoutsAmount != null ? pendingPayoutsAmount : BigDecimal.ZERO)
                .completedPayoutsCount(completedPayoutsCount)
                .build();
    }

    @Transactional(readOnly = true)
    public Page<DonationResponse> getDonationHistory(Long userId, Pageable pageable) {
        return donationService.getReceivedDonations(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<PayoutResponse> getPayoutHistory(Long userId, Pageable pageable) {
        return payoutService.getUserPayouts(userId, pageable);
    }

    @Transactional(readOnly = true)
    public RevenueAnalyticsResponse getRevenueAnalytics(Long userId, int days) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDateTime startDate = LocalDateTime.now().minusDays(days);

        List<Object[]> dailyData = donationRepository.getDailyRevenue(userId, startDate);

        Map<LocalDate, RevenueAnalyticsResponse.DailyRevenue> revenueMap = dailyData.stream()
                .collect(Collectors.toMap(
                        row -> ((java.sql.Date) row[0]).toLocalDate(),
                        row -> RevenueAnalyticsResponse.DailyRevenue.builder()
                                .date(((java.sql.Date) row[0]).toLocalDate())
                                .amount((BigDecimal) row[1])
                                .donationCount(((Number) row[2]).longValue())
                                .build()
                ));

        List<RevenueAnalyticsResponse.DailyRevenue> completeRevenue = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = currentDate.minusDays(i);
            completeRevenue.add(revenueMap.getOrDefault(date,
                    RevenueAnalyticsResponse.DailyRevenue.builder()
                            .date(date)
                            .amount(BigDecimal.ZERO)
                            .donationCount(0L)
                            .build()
            ));
        }

        BigDecimal periodTotal = completeRevenue.stream()
                .map(RevenueAnalyticsResponse.DailyRevenue::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Long periodDonationCount = completeRevenue.stream()
                .map(RevenueAnalyticsResponse.DailyRevenue::getDonationCount)
                .reduce(0L, Long::sum);

        return RevenueAnalyticsResponse.builder()
                .period(days + " days")
                .dailyRevenue(completeRevenue)
                .periodTotal(periodTotal)
                .periodDonationCount(periodDonationCount)
                .build();
    }
}