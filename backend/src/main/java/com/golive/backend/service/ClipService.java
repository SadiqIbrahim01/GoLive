package com.golive.backend.service;

import com.golive.backend.domain.clip.Clip;
import com.golive.backend.domain.clip.ClipStatus;
import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.clip.ClipResponse;
import com.golive.backend.dto.clip.CreateClipRequest;
import com.golive.backend.dto.clip.UpdateClipRequest;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.repository.ClipRepository;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class ClipService {

    private final ClipRepository clipRepository;
    private final StreamRepository streamRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    /**
     * Create a new clip from a stream
     */
    @Transactional
    public ClipResponse createClip(String username, CreateClipRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Stream stream = streamRepository.findById(request.getStreamId())
                .orElseThrow(() -> new RuntimeException("Stream not found"));

        // Validate duration
        if (request.getDuration() > 60) {
            throw new IllegalArgumentException("Clip duration cannot exceed 60 seconds");
        }

        // Create clip
        Clip clip = Clip.builder()
                .stream(stream)
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .startTime(request.getStartTime())
                .duration(request.getDuration())
                .status(ClipStatus.PROCESSING)
                .build();

        clip = clipRepository.save(clip);

        // TODO: Trigger actual clip processing (FFmpeg, cloud processing, etc.)
        // For now, we'll mark it as ready immediately with a placeholder URL
        String placeholderUrl = generatePlaceholderClipUrl(stream, clip);
        clip.markAsReady(placeholderUrl);
        clip = clipRepository.save(clip);

        auditService.logAction(user.getId(), "CLIP_CREATED", "Clip", clip.getId(),
                "Stream: " + stream.getId() + ", Duration: " + request.getDuration() + "s");

        log.info("Clip created: id={}, stream={}, user={}", clip.getId(), stream.getId(), username);

        return ClipResponse.fromClip(clip);
    }

    /**
     * Get clip by ID
     */
    @Transactional
    public ClipResponse getClipById(Long clipId) {
        Clip clip = clipRepository.findById(clipId)
                .orElseThrow(() -> new RuntimeException("Clip not found"));

        // Increment view count
        clip.incrementViewCount();
        clipRepository.save(clip);

        return ClipResponse.fromClip(clip);
    }

    /**
     * Update clip metadata
     */
    @Transactional
    public ClipResponse updateClip(String username, Long clipId, UpdateClipRequest request) {
        Clip clip = clipRepository.findById(clipId)
                .orElseThrow(() -> new RuntimeException("Clip not found"));

        // Check ownership
        if (!clip.getUser().getUsername().equals(username)) {
            throw new RuntimeException("You can only update your own clips");
        }

        // Update fields
        if (request.getTitle() != null) {
            clip.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            clip.setDescription(request.getDescription());
        }

        clip = clipRepository.save(clip);

        auditService.logAction(clip.getUser().getId(), "CLIP_UPDATED", "Clip", clip.getId(), null);

        log.info("Clip updated: id={}, user={}", clipId, username);

        return ClipResponse.fromClip(clip);
    }

    /**
     * Delete clip
     */
    @Transactional
    public MessageResponse deleteClip(String username, Long clipId) {
        Clip clip = clipRepository.findById(clipId)
                .orElseThrow(() -> new RuntimeException("Clip not found"));

        // Check ownership
        if (!clip.getUser().getUsername().equals(username)) {
            throw new RuntimeException("You can only delete your own clips");
        }

        auditService.logAction(clip.getUser().getId(), "CLIP_DELETED", "Clip", clip.getId(), null);

        clipRepository.delete(clip);

        log.info("Clip deleted: id={}, user={}", clipId, username);

        return MessageResponse.of("Clip deleted successfully");
    }

    /**
     * Get clips from a specific stream
     */
    @Transactional(readOnly = true)
    public Page<ClipResponse> getStreamClips(Long streamId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Clip> clips = clipRepository.findByStreamId(streamId, pageable);

        return clips.map(ClipResponse::fromClip);
    }

    /**
     * Get clips created by a user
     */
    @Transactional(readOnly = true)
    public Page<ClipResponse> getUserClips(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Clip> clips = clipRepository.findByUserId(userId, pageable);

        return clips.map(ClipResponse::fromClip);
    }

    /**
     * Get clips from a specific streamer's streams
     */
    @Transactional(readOnly = true)
    public Page<ClipResponse> getStreamerClips(Long streamerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Clip> clips = clipRepository.findByStreamerId(streamerId, pageable);

        return clips.map(ClipResponse::fromClip);
    }

    /**
     * Get recent clips
     */
    @Transactional(readOnly = true)
    public Page<ClipResponse> getRecentClips(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Clip> clips = clipRepository.findRecentClips(pageable);

        return clips.map(ClipResponse::fromClip);
    }

    /**
     * Get trending clips (most viewed in last 7 days)
     */
    @Transactional(readOnly = true)
    public Page<ClipResponse> getTrendingClips(int page, int size) {
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        Pageable pageable = PageRequest.of(page, size);
        Page<Clip> clips = clipRepository.findTrendingClips(since, pageable);

        log.info("Found {} trending clips", clips.getTotalElements());

        return clips.map(ClipResponse::fromClip);
    }

    /**
     * Get popular clips (all time)
     */
    @Transactional(readOnly = true)
    public Page<ClipResponse> getPopularClips(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Clip> clips = clipRepository.findPopularClips(pageable);

        return clips.map(ClipResponse::fromClip);
    }

    /**
     * Search clips
     */
    @Transactional(readOnly = true)
    public Page<ClipResponse> searchClips(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Clip> clips = clipRepository.searchClips(query, pageable);

        log.info("Search clips: query='{}', results={}", query, clips.getTotalElements());

        return clips.map(ClipResponse::fromClip);
    }

    /**
     * Generate placeholder clip URL (TODO: Replace with actual video processing)
     */
    private String generatePlaceholderClipUrl(Stream stream, Clip clip) {
        // In production, this would be the actual processed clip URL
        // For now, return a placeholder that points to the stream's VOD
        return String.format("/clips/%d/video.mp4", clip.getId());
    }
}