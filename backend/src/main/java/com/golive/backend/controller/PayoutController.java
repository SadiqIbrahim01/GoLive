package com.golive.backend.controller;

import com.golive.backend.dto.payment.CreatePayoutRequest;
import com.golive.backend.dto.payment.PayoutResponse;
import com.golive.backend.security.UserPrincipal;
import com.golive.backend.service.PayoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payouts")
@RequiredArgsConstructor
public class PayoutController {

    private final PayoutService payoutService;

    /**
     * Request a payout
     */
    @PostMapping
    public ResponseEntity<PayoutResponse> requestPayout(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody CreatePayoutRequest request) {

        PayoutResponse response = payoutService.requestPayout(
                userPrincipal.getId(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get my payout history
     */
    @GetMapping("/my-payouts")
    public ResponseEntity<Page<PayoutResponse>> getMyPayouts(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<PayoutResponse> payouts = payoutService.getUserPayouts(
                userPrincipal.getId(),
                pageable
        );

        return ResponseEntity.ok(payouts);
    }

    /**
     * Get pending payouts (admin only - will add role check later)
     */
    @GetMapping("/pending")
    public ResponseEntity<Page<PayoutResponse>> getPendingPayouts(
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<PayoutResponse> payouts = payoutService.getPendingPayouts(pageable);
        return ResponseEntity.ok(payouts);
    }

    /**
     * Approve a payout (admin only - will add role check later)
     */
    @PostMapping("/{payoutId}/approve")
    public ResponseEntity<PayoutResponse> approvePayout(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long payoutId,
            @RequestParam String txHash) {

        PayoutResponse response = payoutService.approvePayout(
                userPrincipal.getId(),
                payoutId,
                txHash
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Mark payout as completed (webhook/system endpoint)
     */
    @PostMapping("/{payoutId}/complete")
    public ResponseEntity<PayoutResponse> completePayout(
            @PathVariable Long payoutId) {

        PayoutResponse response = payoutService.completePayout(payoutId);
        return ResponseEntity.ok(response);
    }
}