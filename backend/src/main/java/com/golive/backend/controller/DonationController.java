package com.golive.backend.controller;

import com.golive.backend.dto.payment.CreateDonationRequest;
import com.golive.backend.dto.payment.DonationResponse;
import com.golive.backend.dto.payment.DonationStatsResponse;
import com.golive.backend.security.UserPrincipal;
import com.golive.backend.service.DonationService;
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
@RequestMapping("/api/v1/donations")
@RequiredArgsConstructor
public class DonationController {

    private final DonationService donationService;

    /**
     * Create a donation
     */
    @PostMapping
    public ResponseEntity<DonationResponse> createDonation(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody CreateDonationRequest request) {

        DonationResponse response = donationService.createDonation(
                userPrincipal.getId(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Confirm a donation (admin/webhook endpoint)
     */
    @PostMapping("/{donationId}/confirm")
    public ResponseEntity<DonationResponse> confirmDonation(
            @PathVariable Long donationId) {

        DonationResponse response = donationService.confirmDonation(donationId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get donations received by current user
     */
    @GetMapping("/received")
    public ResponseEntity<Page<DonationResponse>> getReceivedDonations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DonationResponse> donations = donationService.getReceivedDonations(
                userPrincipal.getId(),
                pageable
        );

        return ResponseEntity.ok(donations);
    }

    /**
     * Get donations given by current user
     */
    @GetMapping("/given")
    public ResponseEntity<Page<DonationResponse>> getGivenDonations(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DonationResponse> donations = donationService.getGivenDonations(
                userPrincipal.getId(),
                pageable
        );

        return ResponseEntity.ok(donations);
    }

    /**
     * Get donation stats for current user
     */
    @GetMapping("/stats")
    public ResponseEntity<DonationStatsResponse> getDonationStats(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        DonationStatsResponse stats = donationService.getDonationStats(
                userPrincipal.getId()
        );

        return ResponseEntity.ok(stats);
    }
}