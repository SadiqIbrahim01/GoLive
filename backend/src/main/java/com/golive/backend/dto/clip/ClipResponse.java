package com.golive.backend.dto.clip;

import com.golive.backend.domain.clip.Clip;
import com.golive.backend.domain.clip.ClipStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClipResponse {

    private Long id;
    private Long streamId;
    private String streamTitle;
    private Long userId;
    private String username;
    private String title;
    private String description;
    private Integer startTime;
    private Integer duration;
    private String clipUrl;
    private String thumbnailUrl;
    private ClipStatus status;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ClipResponse fromClip(Clip clip) {
        return ClipResponse.builder()
                .id(clip.getId())
                .streamId(clip.getStream().getId())
                .streamTitle(clip.getStream().getTitle())
                .userId(clip.getUser().getId())
                .username(clip.getUser().getUsername())
                .title(clip.getTitle())
                .description(clip.getDescription())
                .startTime(clip.getStartTime())
                .duration(clip.getDuration())
                .clipUrl(clip.getClipUrl())
                .thumbnailUrl(clip.getThumbnailUrl())
                .status(clip.getStatus())
                .viewCount(clip.getViewCount())
                .createdAt(clip.getCreatedAt())
                .updatedAt(clip.getUpdatedAt())
                .build();
    }
}