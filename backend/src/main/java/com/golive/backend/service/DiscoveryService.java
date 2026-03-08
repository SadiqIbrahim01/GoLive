package com.golive.backend.service;

import com.golive.backend.domain.social.Follow;
import com.golive.backend.domain.stream.Category;
import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.discovery.CategoryStatsResponse;
import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.dto.response.UserResponse;
import com.golive.backend.repository.CategoryRepository;
import com.golive.backend.repository.FollowRepository;
import com.golive.backend.repository.StreamRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscoveryService {

    private final StreamRepository streamRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final FollowRepository followRepository;

    /**
     * Get trending streams (most viewers in last 24 hours)
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getTrendingStreams(int page, int size) {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        Pageable pageable = PageRequest.of(page, size);

        Page<Stream> trendingStreams = streamRepository.findTrendingStreams(since, pageable);

        log.info("Found {} trending streams", trendingStreams.getTotalElements());

        return trendingStreams.map(StreamResponse::fromStream);
    }

    /**
     * Get recently started live streams
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getRecentlyLiveStreams(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Stream> recentStreams = streamRepository.findRecentlyStartedStreams(pageable);

        log.info("Found {} recently started streams", recentStreams.getTotalElements());

        return recentStreams.map(StreamResponse::fromStream);
    }

    /**
     * Get popular streams (by total views)
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getPopularStreams(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Stream> popularStreams = streamRepository.findPopularStreams(pageable);

        log.info("Found {} popular streams", popularStreams.getTotalElements());

        return popularStreams.map(StreamResponse::fromStream);
    }

    /**
     * Get popular streamers (by follower count)
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getPopularStreamers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<User> popularStreamers = userRepository.findPopularStreamers(pageable);

        log.info("Found {} popular streamers", popularStreamers.getTotalElements());

        return popularStreamers.map(UserResponse::fromUser);
    }

    /**
     * Get recently joined streamers
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getRecentStreamers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<User> recentStreamers = userRepository.findRecentStreamers(pageable);

        log.info("Found {} recent streamers", recentStreamers.getTotalElements());

        return recentStreamers.map(UserResponse::fromUser);
    }

    /**
     * Get category statistics (categories with live streams)
     */
    @Transactional(readOnly = true)
    public List<CategoryStatsResponse> getCategoryStats() {
        List<Category> categories = categoryRepository.findAllOrderedByPopularity();

        List<CategoryStatsResponse> stats = new ArrayList<>();
        int rank = 1;

        for (Category category : categories) {
            if (category.getStreamCount() > 0) {
                stats.add(CategoryStatsResponse.fromCategory(category, rank));
                rank++;
            }
        }

        log.info("Generated statistics for {} categories", stats.size());

        return stats;
    }

    /**
     * Get top N categories by stream count
     */
    @Transactional(readOnly = true)
    public List<CategoryStatsResponse> getTopCategories(int limit) {
        List<Category> topCategories = categoryRepository.findCategoriesWithActiveStreams();

        List<CategoryStatsResponse> stats = new ArrayList<>();
        int rank = 1;

        for (Category category : topCategories) {
            if (rank > limit) break;
            stats.add(CategoryStatsResponse.fromCategory(category, rank));
            rank++;
        }

        log.info("Retrieved top {} categories", stats.size());

        return stats;
    }

    /**
     * Get recommended streams for a user (personalized)
     * Algorithm:
     * 1. Streams from users they follow
     * 2. Streams in categories they watch
     * 3. Popular streams
     */
    @Transactional(readOnly = true)
    public Page<StreamResponse> getRecommendedStreams(String username, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get user's followings
        Page<Follow> followings = followRepository.findByFollowerId(user.getId(), Pageable.unpaged());
        List<Long> followingIds = followings.getContent().stream()
                .map(follow -> follow.getFollowing().getId())
                .collect(Collectors.toList());

        Pageable pageable = PageRequest.of(page, size);

        // If user follows people, show their live streams first
        if (!followingIds.isEmpty()) {
            Page<Stream> recommendedStreams = streamRepository.findLiveStreamsByUserIds(followingIds, pageable);

            // If we have enough results from followings, return those
            if (recommendedStreams.getTotalElements() >= size) {
                log.info("Recommended {} streams from followings for {}", recommendedStreams.getTotalElements(), username);
                return recommendedStreams.map(StreamResponse::fromStream);
            }
        }

        // Otherwise, fall back to trending streams
        log.info("Recommended trending streams for {} (no followings or not enough)", username);
        return getTrendingStreams(page, size);
    }

    /**
     * Get recommended streamers for a user to follow
     * Simplified version - returns popular streamers
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getRecommendedStreamers(String username, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Pageable pageable = PageRequest.of(page, size);

        // Get popular streamers (simplified - client can filter if needed)
        Page<User> popularStreamers = userRepository.findPopularStreamers(pageable);

        log.info("Recommended {} streamers for {}", popularStreamers.getTotalElements(), username);

        // Convert to UserResponse
        return popularStreamers.map(UserResponse::fromUser);
    }

    /**
     * Get discovery statistics (simplified version)
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getDiscoveryStats() {
        Map<String, Object> stats = new HashMap<>();

        try {
            // Total live streams
            long totalLiveStreams = streamRepository.countLiveStreams();
            stats.put("totalLiveStreams", totalLiveStreams);

            // Total streamers
            Page<User> streamersPage = userRepository.findPopularStreamers(PageRequest.of(0, 1));
            stats.put("totalStreamers", streamersPage.getTotalElements());

            // Active categories - simplified (count all categories, not just with streams)
            long totalCategories = categoryRepository.count();
            stats.put("totalCategories", totalCategories);

            log.info("Generated discovery statistics: {}", stats);

        } catch (Exception e) {
            log.error("Error generating discovery stats", e);
            stats.put("error", e.getMessage());
        }

        return stats;
    }
}