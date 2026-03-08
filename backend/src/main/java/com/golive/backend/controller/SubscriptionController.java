package com.golive.backend.controller;

import com.golive.backend.dto.subscription.CreateSubscriptionRequest;
import com.golive.backend.dto.subscription.SubscriptionResponse;
import com.golive.backend.security.UserPrincipal;
import com.golive.backend.service.SubscriptionService;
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
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<SubscriptionResponse> subscribe(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody CreateSubscriptionRequest request) {

        SubscriptionResponse response = subscriptionService.subscribe(
                userPrincipal.getId(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-subscriptions")
    public ResponseEntity<Page<SubscriptionResponse>> getMySubscriptions(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<SubscriptionResponse> response = subscriptionService.getUserSubscriptions(
                userPrincipal.getId(),
                pageable
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-subscribers")
    public ResponseEntity<Page<SubscriptionResponse>> getMySubscribers(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<SubscriptionResponse> response = subscriptionService.getCreatorSubscribers(
                userPrincipal.getId(),
                pageable
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> getSubscription(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {

        SubscriptionResponse response = subscriptionService.getSubscription(
                id,
                userPrincipal.getId()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<SubscriptionResponse> cancelSubscription(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {

        SubscriptionResponse response = subscriptionService.cancelSubscription(
                id,
                userPrincipal.getId()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reactivate")
    public ResponseEntity<SubscriptionResponse> reactivateSubscription(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {

        SubscriptionResponse response = subscriptionService.reactivateSubscription(
                id,
                userPrincipal.getId()
        );

        return ResponseEntity.ok(response);
    }
}