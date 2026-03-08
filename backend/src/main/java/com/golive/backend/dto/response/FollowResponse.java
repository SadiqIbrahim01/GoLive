package com.golive.backend.dto.response;

import com.golive.backend.domain.social.Follow;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FollowResponse {

    private Long id;
    private Long followerId;
    private String followerUsername;
    private Long followingId;
    private String followingUsername;
    private LocalDateTime createdAt;

    public static FollowResponse fromFollow(Follow follow) {
        return FollowResponse.builder()
                .id(follow.getId())
                .followerId(follow.getFollower().getId())
                .followerUsername(follow.getFollower().getUsername())
                .followingId(follow.getFollowing().getId())
                .followingUsername(follow.getFollowing().getUsername())
                .createdAt(follow.getCreatedAt())
                .build();
    }
}