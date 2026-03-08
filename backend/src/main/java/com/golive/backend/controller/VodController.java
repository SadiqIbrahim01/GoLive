package com.golive.backend.controller;

import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.service.VodService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller for VOD (Video on Demand) management
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/vods")
@RequiredArgsConstructor
public class VodController {

    private final VodService vodService;

    /**
     * Get all VODs (paginated)
     * GET /api/v1/vods
     */
    @GetMapping
    public ResponseEntity<Page<StreamResponse>> getAllVods(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "endedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        Sort.Direction direction = sortDirection.equalsIgnoreCase("ASC") ?
                Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<StreamResponse> vods = vodService.getAllVods(pageable);

        log.info("📺 Retrieved {} VODs (page {}/{})", vods.getNumberOfElements(), page + 1, vods.getTotalPages());

        return ResponseEntity.ok(vods);
    }

    /**
     * Get VODs for a specific user
     * GET /api/v1/vods/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<StreamResponse>> getUserVods(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "endedAt"));
        Page<StreamResponse> vods = vodService.getUserVods(userId, pageable);

        log.info("📺 Retrieved {} VODs for user {}", vods.getNumberOfElements(), userId);

        return ResponseEntity.ok(vods);
    }

    /**
     * Get VODs for a specific category
     * GET /api/v1/vods/category/{categoryId}
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<StreamResponse>> getCategoryVods(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "endedAt"));
        Page<StreamResponse> vods = vodService.getCategoryVods(categoryId, pageable);

        log.info("📺 Retrieved {} VODs for category {}", vods.getNumberOfElements(), categoryId);

        return ResponseEntity.ok(vods);
    }

    /**
     * Get single VOD by ID
     * GET /api/v1/vods/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<StreamResponse> getVodById(@PathVariable Long id) {
        StreamResponse vod = vodService.getVodById(id);

        log.info("📺 Retrieved VOD: {} ({})", vod.getId(), vod.getTitle());

        return ResponseEntity.ok(vod);
    }

    /**
     * Get VOD for a specific stream
     * GET /api/v1/vods/stream/{streamId}
     */
    @GetMapping("/stream/{streamId}")
    public ResponseEntity<StreamResponse> getVodForStream(@PathVariable Long streamId) {
        StreamResponse vod = vodService.getVodForStream(streamId);

        log.info("📺 Retrieved VOD for stream: {}", streamId);

        return ResponseEntity.ok(vod);
    }

    /**
     * Search VODs
     * GET /api/v1/vods/search?q=query
     */
    @GetMapping("/search")
    public ResponseEntity<Page<StreamResponse>> searchVods(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "endedAt"));
        Page<StreamResponse> vods = vodService.searchVods(q, pageable);

        log.info("🔍 Search VODs: '{}' - {} results", q, vods.getTotalElements());

        return ResponseEntity.ok(vods);
    }

    /**
     * Delete VOD (soft delete)
     * DELETE /api/v1/vods/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteVod(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String username = authentication.getName();
        MessageResponse response = vodService.deleteVod(username, id);

        log.info("🗑️  User {} deleted VOD {}", username, id);

        return ResponseEntity.ok(response);
    }

    /**
     * Restore deleted VOD
     * POST /api/v1/vods/{id}/restore
     */
    @PostMapping("/{id}/restore")
    public ResponseEntity<MessageResponse> restoreVod(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String username = authentication.getName();
        MessageResponse response = vodService.restoreVod(username, id);

        log.info("♻️  User {} restored VOD {}", username, id);

        return ResponseEntity.ok(response);
    }

    /**
     * Get user's deleted VODs (within grace period)
     * GET /api/v1/vods/deleted
     */
    @GetMapping("/deleted")
    public ResponseEntity<Page<StreamResponse>> getDeletedVods(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "deletedAt"));
        Page<StreamResponse> vods = vodService.getUserDeletedVods(username, pageable);

        log.info("🗑️  Retrieved {} deleted VODs for user {}", vods.getNumberOfElements(), username);

        return ResponseEntity.ok(vods);
    }

    @PostMapping("/admin/cleanup")
    public ResponseEntity<Map<String, Integer>> runCleanup() {
        int hardDeleted = vodService.hardDeleteExpiredVods();
        int softDeleted = vodService.enforceRetentionPolicies();

        return ResponseEntity.ok(Map.of(
                "hardDeleted", hardDeleted,
                "softDeleted", softDeleted
        ));
    }
}