package com.golive.backend.controller;

import com.golive.backend.dto.discovery.CategoryStatsResponse;
import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.dto.response.UserResponse;
import com.golive.backend.service.DiscoveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/discovery")
@RequiredArgsConstructor
public class DiscoveryController {

    private final DiscoveryService discoveryService;


    @GetMapping("/trending")
    public ResponseEntity<Page<StreamResponse>> getTrendingStreams(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching trending streams: page={}, size={}", page, size);

        Page<StreamResponse> trending = discoveryService.getTrendingStreams(page, size);

        return ResponseEntity.ok(trending);
    }


    @GetMapping("/recent")
    public ResponseEntity<Page<StreamResponse>> getRecentStreams(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching recently started streams: page={}, size={}", page, size);

        Page<StreamResponse> recent = discoveryService.getRecentlyLiveStreams(page, size);

        return ResponseEntity.ok(recent);
    }

    @GetMapping("/popular")
    public ResponseEntity<Page<StreamResponse>> getPopularStreams(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching popular streams: page={}, size={}", page, size);

        Page<StreamResponse> popular = discoveryService.getPopularStreams(page, size);

        return ResponseEntity.ok(popular);
    }

    @GetMapping("/streamers/popular")
    public ResponseEntity<Page<UserResponse>> getPopularStreamers(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching popular streamers: page={}, size={}", page, size);

        Page<UserResponse> popular = discoveryService.getPopularStreamers(page, size);

        return ResponseEntity.ok(popular);
    }

    @GetMapping("/streamers/recent")
    public ResponseEntity<Page<UserResponse>> getRecentStreamers(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching recent streamers: page={}, size={}", page, size);

        Page<UserResponse> recent = discoveryService.getRecentStreamers(page, size);

        return ResponseEntity.ok(recent);
    }

    @GetMapping("/categories/stats")
    public ResponseEntity<List<CategoryStatsResponse>> getCategoryStats() {
        log.info("Fetching category statistics");

        List<CategoryStatsResponse> stats = discoveryService.getCategoryStats();

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/categories/top")
    public ResponseEntity<List<CategoryStatsResponse>> getTopCategories(
            @RequestParam(name = "limit", defaultValue = "10") @Min(1) @Max(50) Integer limit
    ) {
        log.info("Fetching top {} categories", limit);

        List<CategoryStatsResponse> topCategories = discoveryService.getTopCategories(limit);

        return ResponseEntity.ok(topCategories);
    }

    @GetMapping("/recommended/streams")
    public ResponseEntity<Page<StreamResponse>> getRecommendedStreams(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        String username = userDetails.getUsername();
        log.info("Fetching recommended streams for user: {}", username);

        Page<StreamResponse> recommended = discoveryService.getRecommendedStreams(username, page, size);

        return ResponseEntity.ok(recommended);
    }

    @GetMapping("/recommended/streamers")
    public ResponseEntity<Page<UserResponse>> getRecommendedStreamers(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        String username = userDetails.getUsername();
        log.info("Fetching recommended streamers for user: {}", username);

        Page<UserResponse> recommended = discoveryService.getRecommendedStreamers(username, page, size);

        return ResponseEntity.ok(recommended);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDiscoveryStats() {
        log.info("Fetching discovery statistics");

        Map<String, Object> stats = discoveryService.getDiscoveryStats();

        return ResponseEntity.ok(stats);
    }
}