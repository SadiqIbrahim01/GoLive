package com.golive.backend.controller;

import com.golive.backend.dto.dashboard.EarningsOverviewResponse;
import com.golive.backend.dto.dashboard.RevenueAnalyticsResponse;
import com.golive.backend.dto.payment.DonationResponse;
import com.golive.backend.dto.payment.PayoutResponse;
import com.golive.backend.security.UserPrincipal;
import com.golive.backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/earnings")
    public ResponseEntity<EarningsOverviewResponse> getEarningsOverview(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        EarningsOverviewResponse response = dashboardService.getEarningsOverview(
                userPrincipal.getId()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/donations")
    public ResponseEntity<Page<DonationResponse>> getDonationHistory(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DonationResponse> response = dashboardService.getDonationHistory(
                userPrincipal.getId(),
                pageable
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/payouts")
    public ResponseEntity<Page<PayoutResponse>> getPayoutHistory(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<PayoutResponse> response = dashboardService.getPayoutHistory(
                userPrincipal.getId(),
                pageable
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/revenue-analytics")
    public ResponseEntity<RevenueAnalyticsResponse> getRevenueAnalytics(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "30") int days) {

        if (days < 1 || days > 365) {
            days = 30;
        }

        RevenueAnalyticsResponse response = dashboardService.getRevenueAnalytics(
                userPrincipal.getId(),
                days
        );

        return ResponseEntity.ok(response);
    }
}