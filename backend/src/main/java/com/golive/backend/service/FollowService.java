package com.golive.backend.service;

import com.golive.backend.domain.notification.NotificationType;
import com.golive.backend.domain.social.Follow;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.response.FollowResponse;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.repository.FollowRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Transactional
    public MessageResponse followUser(String username, Long targetUserId) {
        User follower = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User following = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("Target user not found"));

        // Can't follow yourself
        if (follower.getId().equals(following.getId())) {
            throw new RuntimeException("You cannot follow yourself");
        }

        // Check if already following
        if (followRepository.existsByFollowerIdAndFollowingId(follower.getId(), following.getId())) {
            throw new RuntimeException("You are already following this user");
        }

        // Create follow relationship
        Follow follow = Follow.builder()
                .follower(follower)
                .following(following)
                .build();

        followRepository.save(follow);

        // Update follower counts
        follower.setFollowingCount(follower.getFollowingCount() + 1);
        following.setFollowerCount(following.getFollowerCount() + 1);
        userRepository.save(follower);
        userRepository.save(following);

        // Create notification for the followed user
        notificationService.createNotification(
                following.getId(),
                NotificationType.NEW_FOLLOWER,
                "New Follower",
                follower.getUsername() + " is now following you!",
                "/profile/" + follower.getUsername()
        );

        // Audit log
        auditService.logAction(follower.getId(), "USER_FOLLOWED", "User", following.getId(),
                "Followed: " + following.getUsername());

        return MessageResponse.of("Successfully followed " + following.getUsername());
    }

    @Transactional
    public MessageResponse unfollowUser(String username, Long targetUserId) {
        User follower = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User following = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("Target user not found"));

        // Find and delete follow relationship
        Follow follow = followRepository.findByFollowerIdAndFollowingId(follower.getId(), following.getId())
                .orElseThrow(() -> new RuntimeException("You are not following this user"));

        followRepository.delete(follow);

        // Update follower counts
        follower.setFollowingCount(Math.max(0, follower.getFollowingCount() - 1));
        following.setFollowerCount(Math.max(0, following.getFollowerCount() - 1));
        userRepository.save(follower);
        userRepository.save(following);

        // Audit log
        auditService.logAction(follower.getId(), "USER_UNFOLLOWED", "User", following.getId(),
                "Unfollowed: " + following.getUsername());

        return MessageResponse.of("Successfully unfollowed " + following.getUsername());
    }

    @Transactional(readOnly = true)
    public Page<FollowResponse> getFollowers(Long userId, Pageable pageable) {
        return followRepository.findByFollowingId(userId, pageable)
                .map(FollowResponse::fromFollow);
    }

    @Transactional(readOnly = true)
    public Page<FollowResponse> getFollowing(Long userId, Pageable pageable) {
        return followRepository.findByFollowerId(userId, pageable)
                .map(FollowResponse::fromFollow);
    }

    @Transactional(readOnly = true)
    public boolean isFollowing(Long followerId, Long followingId) {
        return followRepository.existsByFollowerIdAndFollowingId(followerId, followingId);
    }

    @Transactional(readOnly = true)
    public List<Long> getFollowingIds(Long userId) {
        return followRepository.findFollowingIdsByFollowerId(userId);
    }
}