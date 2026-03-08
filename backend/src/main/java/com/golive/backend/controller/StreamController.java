package com.golive.backend.controller;

import com.golive.backend.domain.user.User;
import com.golive.backend.repository.UserRepository;
import com.golive.backend.dto.request.CreateStreamRequest;
import com.golive.backend.dto.request.UpdateStreamRequest;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.response.StreamKeyResponse;
import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.service.FollowService;
import com.golive.backend.service.StreamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/streams")
@RequiredArgsConstructor
public class StreamController {

    private final StreamService streamService;
    private final UserRepository userRepository;
    private final FollowService followService;

    @PostMapping
    public ResponseEntity<StreamKeyResponse> createStream(
            @AuthenticationPrincipal String username,
            @Valid @RequestBody CreateStreamRequest request
    ) {
        StreamKeyResponse response = streamService.createStream(username, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StreamResponse> getStreamById(@PathVariable Long id) {
        StreamResponse stream = streamService.getStreamById(id);
        return ResponseEntity.ok(stream);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StreamResponse> updateStream(
            @AuthenticationPrincipal String username,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStreamRequest request
    ) {
        StreamResponse stream = streamService.updateStream(username, id, request);
        return ResponseEntity.ok(stream);
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<MessageResponse> endStream(
            @AuthenticationPrincipal String username,
            @PathVariable Long id
    ) {
        MessageResponse response = streamService.endStream(username, id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteStream(
            @AuthenticationPrincipal String username,
            @PathVariable Long id
    ) {
        MessageResponse response = streamService.deleteStream(username, id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/regenerate-key")
    public ResponseEntity<StreamKeyResponse> regenerateStreamKey(
            @AuthenticationPrincipal String username,
            @PathVariable Long id
    ) {
        StreamKeyResponse response = streamService.regenerateStreamKey(username, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/live")
    public ResponseEntity<Page<StreamResponse>> getLiveStreams(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "viewerCount") String sort,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        Page<StreamResponse> streams = streamService.getLiveStreams(pageable);
        return ResponseEntity.ok(streams);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<StreamResponse>> searchStreams(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StreamResponse> streams = streamService.searchLiveStreams(q, pageable);
        return ResponseEntity.ok(streams);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<StreamResponse>> getUserStreams(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<StreamResponse> streams = streamService.getUserStreams(userId, pageable);
        return ResponseEntity.ok(streams);
    }

    @GetMapping("/my-streams")
    public ResponseEntity<Page<StreamResponse>> getMyStreams(
            @AuthenticationPrincipal String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<StreamResponse> streams = streamService.getUserStreams(user.getId(), pageable);
        return ResponseEntity.ok(streams);
    }

    @GetMapping("/following-feed")
    public ResponseEntity<Page<StreamResponse>> getFollowingFeed(
            @AuthenticationPrincipal String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Page<StreamResponse> streams = streamService.getFollowingFeed(username, page, size);
        return ResponseEntity.ok(streams);
    }
}