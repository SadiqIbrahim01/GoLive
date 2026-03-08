package com.golive.backend.service;

import com.golive.backend.domain.social.Follow;
import com.golive.backend.domain.stream.Category;
import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.stream.StreamStatus;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.request.CreateStreamRequest;
import com.golive.backend.dto.request.UpdateStreamRequest;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.response.StreamKeyResponse;
import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.exception.ActiveStreamExistsException;
import com.golive.backend.exception.StreamNotFoundException;
import com.golive.backend.exception.UnauthorizedStreamAccessException;
import com.golive.backend.repository.FollowRepository;
import com.golive.backend.repository.StreamRepository;
import com.golive.backend.repository.UserRepository;
import com.golive.backend.util.StreamKeyGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StreamService {

    private final StreamRepository streamRepository;
    private final UserRepository userRepository;
    private final CategoryService categoryService;
    private final AuditService auditService;
    private final RoleCheckService roleCheckService;
    private final NotificationService notificationService;
    private final FollowService followService;
    private final FollowRepository followRepository;

    @Transactional
    public StreamKeyResponse createStream(String username, CreateStreamRequest request) {
        roleCheckService.requireStreamerRole(username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (streamRepository.existsByUserIdAndStatus(user.getId(), StreamStatus.LIVE)) {
            throw new ActiveStreamExistsException("You already have an active stream. End it before creating a new one.");
        }

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryService.findCategoryById(request.getCategoryId());
        }

        String streamKey = StreamKeyGenerator.generateStreamKey();

        Stream stream = Stream.builder()
                .user(user)
                .streamKey(streamKey)
                .title(request.getTitle())
                .description(request.getDescription())
                .category(category)
                .status(StreamStatus.OFFLINE)
                .isRecorded(request.getIsRecorded() != null ? request.getIsRecorded() : true)
                .vodRetentionDays(request.getVodRetentionDays() != null ? request.getVodRetentionDays() : 30)
                .build();

        stream = streamRepository.save(stream);

        auditService.logAction(user.getId(), "STREAM_CREATED", "Stream", stream.getId(),
                "Title: " + stream.getTitle());

        return StreamKeyResponse.of(streamKey);
    }

    @Transactional(readOnly = true)
    public StreamResponse getStreamById(Long id) {
        Stream stream = streamRepository.findById(id)
                .orElseThrow(() -> new StreamNotFoundException("Stream not found"));
        return StreamResponse.fromStream(stream);
    }

    @Transactional(readOnly = true)
    public StreamResponse getStreamByKey(String streamKey) {
        Stream stream = streamRepository.findByStreamKey(streamKey)
                .orElseThrow(() -> new StreamNotFoundException("Stream not found"));
        return StreamResponse.fromStream(stream);
    }

    @Transactional
    public StreamResponse updateStream(String username, Long streamId, UpdateStreamRequest request) {
        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new StreamNotFoundException("Stream not found"));

        if (!stream.getUser().getUsername().equals(username)) {
            throw new UnauthorizedStreamAccessException("You can only update your own streams");
        }

        if (request.getTitle() != null) {
            stream.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            stream.setDescription(request.getDescription());
        }

        if (request.getCategoryId() != null) {
            Category oldCategory = stream.getCategory();
            Category newCategory = categoryService.findCategoryById(request.getCategoryId());

            if (oldCategory != null && !oldCategory.getId().equals(newCategory.getId())) {
                if (stream.getStatus() == StreamStatus.LIVE) {
                    categoryService.decrementStreamCount(oldCategory.getId());
                    categoryService.incrementStreamCount(newCategory.getId());
                }
            }

            stream.setCategory(newCategory);
        }

        if (request.getVodRetentionDays() != null) {
            stream.setVodRetentionDays(request.getVodRetentionDays());
        }

        if (request.getIsRecorded() != null) {
            stream.setIsRecorded(request.getIsRecorded());
        }

        stream = streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "STREAM_UPDATED", "Stream", stream.getId(), null);

        return StreamResponse.fromStream(stream);
    }

    @Transactional
    public MessageResponse endStream(String username, Long streamId) {
        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new StreamNotFoundException("Stream not found"));

        if (!stream.getUser().getUsername().equals(username)) {
            throw new UnauthorizedStreamAccessException("You can only end your own streams");
        }

        if (stream.getStatus() != StreamStatus.LIVE) {
            throw new RuntimeException("Stream is not currently live");
        }

        stream.endStream();

        if (stream.getCategory() != null) {
            categoryService.decrementStreamCount(stream.getCategory().getId());
        }

        if (stream.getIsRecorded()) {
            stream.setStatus(StreamStatus.ARCHIVED);
        }

        streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "STREAM_ENDED", "Stream", stream.getId(), null);

        return MessageResponse.of("Stream ended successfully");
    }

    @Transactional
    public MessageResponse deleteStream(String username, Long streamId) {
        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new StreamNotFoundException("Stream not found"));

        if (!stream.getUser().getUsername().equals(username)) {
            throw new UnauthorizedStreamAccessException("You can only delete your own streams");
        }

        if (stream.getStatus() == StreamStatus.LIVE) {
            throw new RuntimeException("Cannot delete a live stream. End it first.");
        }

        if (stream.getCategory() != null && stream.getStatus() == StreamStatus.LIVE) {
            categoryService.decrementStreamCount(stream.getCategory().getId());
        }

        auditService.logAction(stream.getUser().getId(), "STREAM_DELETED", "Stream", stream.getId(), null);

        streamRepository.delete(stream);

        return MessageResponse.of("Stream deleted successfully");
    }

    @Transactional
    public StreamKeyResponse regenerateStreamKey(String username, Long streamId) {
        Stream stream = streamRepository.findById(streamId)
                .orElseThrow(() -> new StreamNotFoundException("Stream not found"));

        if (!stream.getUser().getUsername().equals(username)) {
            throw new UnauthorizedStreamAccessException("You can only regenerate keys for your own streams");
        }

        if (stream.getStatus() == StreamStatus.LIVE) {
            throw new RuntimeException("Cannot regenerate key while stream is live");
        }

        String newStreamKey = StreamKeyGenerator.generateStreamKey();
        stream.setStreamKey(newStreamKey);
        streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "STREAM_KEY_REGENERATED", "Stream", stream.getId(), null);

        return StreamKeyResponse.of(newStreamKey);
    }

    @Transactional(readOnly = true)
    public Page<StreamResponse> getLiveStreams(Pageable pageable) {
        return streamRepository.findByStatus(StreamStatus.LIVE, pageable)
                .map(StreamResponse::fromStream);
    }

    @Transactional(readOnly = true)
    public Page<StreamResponse> getLiveStreamsByCategory(Long categoryId, Pageable pageable) {
        categoryService.findCategoryById(categoryId);
        return streamRepository.findByStatusAndCategoryId(StreamStatus.LIVE, categoryId, pageable)
                .map(StreamResponse::fromStream);
    }

    @Transactional(readOnly = true)
    public Page<StreamResponse> searchLiveStreams(String query, Pageable pageable) {
        return streamRepository.searchLiveStreams(query, pageable)
                .map(StreamResponse::fromStream);
    }

    @Transactional(readOnly = true)
    public Page<StreamResponse> getUserStreams(Long userId, Pageable pageable) {
        return streamRepository.findByUserId(userId, pageable)
                .map(StreamResponse::fromStream);
    }

    @Transactional
    public void goLive(String streamKey) {
        Stream stream = streamRepository.findByStreamKey(streamKey)
                .orElseThrow(() -> new StreamNotFoundException("Invalid stream key"));

        stream.goLive();

        if (stream.getCategory() != null) {
            categoryService.incrementStreamCount(stream.getCategory().getId());
        }

        streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "STREAM_WENT_LIVE", "Stream", stream.getId(), null);
    }

    @Transactional
    public void handleStreamLive(String streamKey) {
        Stream stream = streamRepository.findByStreamKey(streamKey)
                .orElseThrow(() -> new StreamNotFoundException("Invalid stream key"));

        // Important: Access category to ensure it's loaded
        Category category = stream.getCategory();

        stream.goLive();

        if (category != null) {
            System.out.println("📊 Incrementing stream count for category: " + category.getName());
            categoryService.incrementStreamCount(category.getId());
        } else {
            System.out.println("⚠️  Stream has no category");
        }

        stream.setPlaybackUrl("http://localhost:8000/hls/" + streamKey + "/playlist.m3u8");

        streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "STREAM_WENT_LIVE", "Stream", stream.getId(),
                "Stream key: " + streamKey);

        System.out.println("✅ Stream " + streamKey + " is now LIVE");

        // Notify all followers
        notifyFollowers(stream);
    }

    @Transactional
    public void handleStreamEnded(String streamKey) {
        Stream stream = streamRepository.findByStreamKey(streamKey)
                .orElseThrow(() -> new StreamNotFoundException("Invalid stream key"));

        if (stream.getStatus() != StreamStatus.LIVE) {
            return;
        }

        // Important: Access category to ensure it's loaded
        Category category = stream.getCategory();

        stream.endStream();

        if (category != null) {
            System.out.println("📊 Decrementing stream count for category: " + category.getName());
            categoryService.decrementStreamCount(category.getId());
        } else {
            System.out.println("⚠️  Stream has no category");
        }

        if (stream.getIsRecorded()) {
            stream.setStatus(StreamStatus.ARCHIVED);
        }

        streamRepository.save(stream);

        auditService.logAction(stream.getUser().getId(), "STREAM_ENDED", "Stream", stream.getId(),
                "Stream key: " + streamKey);

        System.out.println("✅ Stream " + streamKey + " has ended");
    }

    private void notifyFollowers(Stream stream) {
        try {
            // Get followers OF this user (people who follow the streamer)
            // NOT people the streamer is following
            Page<Follow> followers = followRepository.findByFollowingId(
                    stream.getUser().getId(),
                    Pageable.unpaged()
            );

            for (Follow follow : followers) {
                Long followerId = follow.getFollower().getId();
                notificationService.createNotification(
                        followerId,
                        com.golive.backend.domain.notification.NotificationType.STREAM_LIVE,
                        stream.getUser().getUsername() + " went live!",
                        "Now streaming: " + stream.getTitle(),
                        "/stream/" + stream.getId()
                );
            }

            System.out.println("📢 Notified " + followers.getNumberOfElements() + " followers");
        } catch (Exception e) {
            System.err.println("⚠️  Failed to notify followers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Transactional(readOnly = true)
    public Page<StreamResponse> getFollowingFeed(String username, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Long> followingIds = followService.getFollowingIds(user.getId());

        if (followingIds.isEmpty()) {
            return Page.empty();
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startedAt"));
        return streamRepository.findLiveStreamsByUserIds(followingIds, pageable)
                .map(StreamResponse::fromStream);
    }
}