package com.golive.backend.controller;

import com.golive.backend.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * TEST ONLY - Remove before production deployment.
 * Used to verify email configuration is working correctly.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/test/email")
@RequiredArgsConstructor
public class EmailTestController {

    private final EmailService emailService;

    /**
     * Test 1: Send a welcome email
     * POST /api/v1/test/email/welcome
     * Body: {"to": "your@email.com", "username": "TestUser"}
     */
    @PostMapping("/welcome")
    public ResponseEntity<Map<String, String>> sendWelcomeTest(@RequestBody Map<String, String> body) {
        String to = body.get("to");
        String username = body.getOrDefault("username", "TestUser");

        log.info("Sending test welcome email to: {}", to);
        emailService.sendWelcomeEmail(to, username);

        return ResponseEntity.ok(Map.of(
                "status", "queued",
                "message", "Welcome email queued for: " + to,
                "note", "Check your inbox in a few seconds"
        ));
    }

    /**
     * Test 2: Send a password reset email
     * POST /api/v1/test/email/password-reset
     * Body: {"to": "your@email.com", "username": "TestUser"}
     */
    @PostMapping("/password-reset")
    public ResponseEntity<Map<String, String>> sendPasswordResetTest(@RequestBody Map<String, String> body) {
        String to = body.get("to");
        String username = body.getOrDefault("username", "TestUser");

        log.info("Sending test password reset email to: {}", to);
        emailService.sendPasswordReset(to, username, "TEST-TOKEN-" + System.currentTimeMillis());

        return ResponseEntity.ok(Map.of(
                "status", "queued",
                "message", "Password reset email queued for: " + to
        ));
    }

    /**
     * Test 3: Send a new follower notification
     * POST /api/v1/test/email/new-follower
     * Body: {"to": "your@email.com", "username": "StreamerName", "follower": "FanName"}
     */
    @PostMapping("/new-follower")
    public ResponseEntity<Map<String, String>> sendFollowerTest(@RequestBody Map<String, String> body) {
        String to = body.get("to");
        String username = body.getOrDefault("username", "Streamer");
        String follower = body.getOrDefault("follower", "Fan123");

        log.info("Sending test follower email to: {}", to);
        emailService.sendNewFollowerEmail(to, username, follower);

        return ResponseEntity.ok(Map.of(
                "status", "queued",
                "message", "Follower notification queued for: " + to
        ));
    }

    /**
     * Test 4: Send a subscription notification
     * POST /api/v1/test/email/subscription
     * Body: {"to": "your@email.com"}
     */
    @PostMapping("/subscription")
    public ResponseEntity<Map<String, String>> sendSubscriptionTest(@RequestBody Map<String, String> body) {
        String to = body.get("to");

        log.info("Sending test subscription email to: {}", to);
        emailService.sendSubscriptionReceivedEmail(to, "Streamer", "Fan123", "Premium Tier", 9.99);

        return ResponseEntity.ok(Map.of(
                "status", "queued",
                "message", "Subscription email queued for: " + to
        ));
    }

    /**
     * Test 5: Send a donation notification
     * POST /api/v1/test/email/donation
     * Body: {"to": "your@email.com"}
     */
    @PostMapping("/donation")
    public ResponseEntity<Map<String, String>> sendDonationTest(@RequestBody Map<String, String> body) {
        String to = body.get("to");

        log.info("Sending test donation email to: {}", to);
        emailService.sendDonationReceivedEmail(to, "Streamer", "Fan456",
                25.00, "Great stream! Keep it up! 🔥");

        return ResponseEntity.ok(Map.of(
                "status", "queued",
                "message", "Donation email queued for: " + to
        ));
    }
}