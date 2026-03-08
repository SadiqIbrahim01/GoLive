package com.golive.backend.controller;

import com.golive.backend.dto.clip.ClipResponse;
import com.golive.backend.dto.clip.CreateClipRequest;
import com.golive.backend.dto.clip.UpdateClipRequest;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.service.ClipService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/clips")
@RequiredArgsConstructor
public class ClipController {

    private final ClipService clipService;


    @PostMapping
    public ResponseEntity<ClipResponse> createClip(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateClipRequest request
    ) {
        String username = userDetails.getUsername();
        log.info("Creating clip: user={}, stream={}, duration={}s",
                username, request.getStreamId(), request.getDuration());

        ClipResponse clip = clipService.createClip(username, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(clip);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ClipResponse> getClipById(@PathVariable Long id) {
        log.info("Fetching clip: id={}", id);

        ClipResponse clip = clipService.getClipById(id);

        return ResponseEntity.ok(clip);
    }


    @PutMapping("/{id}")
    public ResponseEntity<ClipResponse> updateClip(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody UpdateClipRequest request
    ) {
        String username = userDetails.getUsername();
        log.info("Updating clip: id={}, user={}", id, username);

        ClipResponse clip = clipService.updateClip(username, id, request);

        return ResponseEntity.ok(clip);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteClip(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id
    ) {
        String username = userDetails.getUsername();
        log.info("Deleting clip: id={}, user={}", id, username);

        MessageResponse response = clipService.deleteClip(username, id);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/stream/{streamId}")
    public ResponseEntity<Page<ClipResponse>> getStreamClips(
            @PathVariable Long streamId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching clips for stream: streamId={}, page={}, size={}", streamId, page, size);

        Page<ClipResponse> clips = clipService.getStreamClips(streamId, page, size);

        return ResponseEntity.ok(clips);
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ClipResponse>> getUserClips(
            @PathVariable Long userId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching clips for user: userId={}, page={}, size={}", userId, page, size);

        Page<ClipResponse> clips = clipService.getUserClips(userId, page, size);

        return ResponseEntity.ok(clips);
    }


    @GetMapping("/streamer/{streamerId}")
    public ResponseEntity<Page<ClipResponse>> getStreamerClips(
            @PathVariable Long streamerId,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching clips for streamer: streamerId={}, page={}, size={}", streamerId, page, size);

        Page<ClipResponse> clips = clipService.getStreamerClips(streamerId, page, size);

        return ResponseEntity.ok(clips);
    }


    @GetMapping("/recent")
    public ResponseEntity<Page<ClipResponse>> getRecentClips(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching recent clips: page={}, size={}", page, size);

        Page<ClipResponse> clips = clipService.getRecentClips(page, size);

        return ResponseEntity.ok(clips);
    }


    @GetMapping("/trending")
    public ResponseEntity<Page<ClipResponse>> getTrendingClips(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching trending clips: page={}, size={}", page, size);

        Page<ClipResponse> clips = clipService.getTrendingClips(page, size);

        return ResponseEntity.ok(clips);
    }


    @GetMapping("/popular")
    public ResponseEntity<Page<ClipResponse>> getPopularClips(
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Fetching popular clips: page={}, size={}", page, size);

        Page<ClipResponse> clips = clipService.getPopularClips(page, size);

        return ResponseEntity.ok(clips);
    }


    @GetMapping("/search")
    public ResponseEntity<Page<ClipResponse>> searchClips(
            @RequestParam(name = "q") String query,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) Integer page,
            @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) Integer size
    ) {
        log.info("Searching clips: query='{}', page={}, size={}", query, page, size);

        Page<ClipResponse> clips = clipService.searchClips(query, page, size);

        return ResponseEntity.ok(clips);
    }
}