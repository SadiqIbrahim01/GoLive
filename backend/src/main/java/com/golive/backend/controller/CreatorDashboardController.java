package com.golive.backend.controller;

import com.golive.backend.dto.payment.CreatorEarningsResponse;
import com.golive.backend.security.UserPrincipal;
import com.golive.backend.service.CreatorEarningsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/creator/dashboard")
@RequiredArgsConstructor
public class CreatorDashboardController {

    private final CreatorEarningsService earningsService;

    /**
     * Get creator earnings and stats
     */
    @GetMapping("/earnings")
    public ResponseEntity<CreatorEarningsResponse> getEarnings(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        CreatorEarningsResponse earnings = earningsService.getCreatorEarnings(
                userPrincipal.getId()
        );

        return ResponseEntity.ok(earnings);
    }
}