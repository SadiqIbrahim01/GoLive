package com.golive.backend.controller;

import com.golive.backend.dto.payment.CreateSubscriptionTierRequest;
import com.golive.backend.dto.payment.SubscriptionTierResponse;
import com.golive.backend.security.UserPrincipal;
import com.golive.backend.service.SubscriptionTierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscription-tiers")
@RequiredArgsConstructor
public class SubscriptionTierController {

    private final SubscriptionTierService subscriptionTierService;

    /**
     * Create a new subscription tier (Creator only)
     */
    @PostMapping
    public ResponseEntity<SubscriptionTierResponse> createTier(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody CreateSubscriptionTierRequest request) {

        SubscriptionTierResponse response = subscriptionTierService.createTier(
                userPrincipal.getId(),
                request
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Get all active tiers for a creator
     */
    @GetMapping("/creator/{username}")
    public ResponseEntity<Page<SubscriptionTierResponse>> getCreatorTiers(
            @PathVariable String username,
            Pageable pageable) {

        Page<SubscriptionTierResponse> tiers = subscriptionTierService.getCreatorTiers(username, pageable);
        return ResponseEntity.ok(tiers);
    }

    /**
     * Get a specific tier by ID
     */
    @GetMapping("/{tierId}")
    public ResponseEntity<SubscriptionTierResponse> getTier(@PathVariable Long tierId) {
        SubscriptionTierResponse response = subscriptionTierService.getTierById(tierId);
        return ResponseEntity.ok(response);
    }

    /**
     * Update a tier (Creator only)
     */
    @PutMapping("/{tierId}")
    public ResponseEntity<SubscriptionTierResponse> updateTier(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long tierId,
            @Valid @RequestBody CreateSubscriptionTierRequest request) {

        SubscriptionTierResponse response = subscriptionTierService.updateTier(
                userPrincipal.getId(),
                tierId,
                request
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Delete (deactivate) a tier (Creator only)
     */
    @DeleteMapping("/{tierId}")
    public ResponseEntity<Void> deleteTier(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long tierId) {

        subscriptionTierService.deleteTier(userPrincipal.getId(), tierId);
        return ResponseEntity.noContent().build();
    }
}