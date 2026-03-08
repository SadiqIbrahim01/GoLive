package com.golive.backend.controller;

import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.tag.CreateTagRequest;
import com.golive.backend.dto.tag.TagResponse;
import com.golive.backend.dto.tag.TagStatsResponse;
import com.golive.backend.service.TagService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    /**
     * Create a new tag
     *
     * POST /api/v1/tags
     *
     * Public endpoint - anyone can create tags
     */
    @PostMapping
    public ResponseEntity<TagResponse> createTag(@Valid @RequestBody CreateTagRequest request) {
        log.info("Creating tag: name={}", request.getName());

        TagResponse tag = tagService.createTag(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(tag);
    }

    /**
     * Get tag by ID
     *
     * GET /api/v1/tags/{id}
     *
     * Public endpoint
     */
    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getTagById(@PathVariable Long id) {
        log.info("Fetching tag: id={}", id);

        TagResponse tag = tagService.getTagById(id);

        return ResponseEntity.ok(tag);
    }

    /**
     * Get tag by name
     *
     * GET /api/v1/tags/name/{name}
     *
     * Public endpoint
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<TagResponse> getTagByName(@PathVariable String name) {
        log.info("Fetching tag by name: name={}", name);

        TagResponse tag = tagService.getTagByName(name);

        return ResponseEntity.ok(tag);
    }

    /**
     * Get all tags
     *
     * GET /api/v1/tags?page=0&size=50
     *
     * Public endpoint
     */
    @GetMapping
    public ResponseEntity<Page<TagResponse>> getAllTags(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "50") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching all tags: page={}, size={}", page, size);

        Page<TagResponse> tags = tagService.getAllTags(page, size);

        return ResponseEntity.ok(tags);
    }

    /**
     * Get trending tags (most used)
     *
     * GET /api/v1/tags/trending?page=0&size=20
     *
     * Public endpoint
     */
    @GetMapping("/trending")
    public ResponseEntity<Page<TagResponse>> getTrendingTags(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching trending tags: page={}, size={}", page, size);

        Page<TagResponse> tags = tagService.getTrendingTags(page, size);

        return ResponseEntity.ok(tags);
    }

    /**
     * Get popular tags with statistics
     *
     * GET /api/v1/tags/popular?limit=10
     *
     * Public endpoint
     */
    @GetMapping("/popular")
    public ResponseEntity<List<TagStatsResponse>> getPopularTags(
            @RequestParam(name = "limit", defaultValue = "10") @Min(1) @Max(50) Integer limit
    ) {
        log.info("Fetching popular tags: limit={}", limit);

        List<TagStatsResponse> tags = tagService.getPopularTags(limit);

        return ResponseEntity.ok(tags);
    }

    /**
     * Search tags
     *
     * GET /api/v1/tags/search?q=gaming&page=0&size=20
     *
     * Public endpoint
     */
    @GetMapping("/search")
    public ResponseEntity<Page<TagResponse>> searchTags(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Searching tags: query='{}', page={}, size={}", query, page, size);

        Page<TagResponse> tags = tagService.searchTags(query, page, size);

        return ResponseEntity.ok(tags);
    }

    /**
     * Get tags for a stream
     *
     * GET /api/v1/tags/stream/{streamId}
     *
     * Public endpoint
     */
    @GetMapping("/stream/{streamId}")
    public ResponseEntity<List<TagResponse>> getStreamTags(@PathVariable Long streamId) {
        log.info("Fetching tags for stream: streamId={}", streamId);

        List<TagResponse> tags = tagService.getStreamTags(streamId);

        return ResponseEntity.ok(tags);
    }

    /**
     * Add tag to stream
     *
     * POST /api/v1/tags/stream/{streamId}/tag/{tagId}
     *
     * Requires authentication (stream owner or admin)
     */
    @PostMapping("/stream/{streamId}/tag/{tagId}")
    public ResponseEntity<MessageResponse> addTagToStream(
            @PathVariable Long streamId,
            @PathVariable Long tagId
    ) {
        log.info("Adding tag to stream: streamId={}, tagId={}", streamId, tagId);

        MessageResponse response = tagService.addTagToStream(streamId, tagId);

        return ResponseEntity.ok(response);
    }

    /**
     * Add multiple tags to stream
     *
     * POST /api/v1/tags/stream/{streamId}/tags
     * Body: ["Gaming", "FPS", "Competitive"]
     *
     * Requires authentication (stream owner or admin)
     */
    @PostMapping("/stream/{streamId}/tags")
    public ResponseEntity<MessageResponse> addTagsToStream(
            @PathVariable Long streamId,
            @RequestBody List<String> tagNames
    ) {
        log.info("Adding tags to stream: streamId={}, tags={}", streamId, tagNames);

        MessageResponse response = tagService.addTagsToStream(streamId, tagNames);

        return ResponseEntity.ok(response);
    }

    /**
     * Remove tag from stream
     *
     * DELETE /api/v1/tags/stream/{streamId}/tag/{tagId}
     *
     * Requires authentication (stream owner or admin)
     */
    @DeleteMapping("/stream/{streamId}/tag/{tagId}")
    public ResponseEntity<MessageResponse> removeTagFromStream(
            @PathVariable Long streamId,
            @PathVariable Long tagId
    ) {
        log.info("Removing tag from stream: streamId={}, tagId={}", streamId, tagId);

        MessageResponse response = tagService.removeTagFromStream(streamId, tagId);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete tag (admin only)
     *
     * DELETE /api/v1/tags/{id}
     *
     * Requires ADMIN role
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> deleteTag(@PathVariable Long id) {
        log.info("Deleting tag: id={}", id);

        MessageResponse response = tagService.deleteTag(id);

        return ResponseEntity.ok(response);
    }
}