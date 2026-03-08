package com.golive.backend.dto.response;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.stream.StreamStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StreamResponse {

    private Long id;
    private Long userId;
    private String username;
    private String title;
    private String description;
    private CategoryResponse category;
    private StreamStatus status;
    private String thumbnailUrl;
    private String playbackUrl;
    private Integer viewerCount;
    private Integer peakViewerCount;
    private Integer totalViews;
    private Boolean isRecorded;
    private String vodUrl;
    private Integer vodRetentionDays;
    private LocalDateTime deletedAt;
    private String thumbnailUrls; // JSON array
    private Integer durationSeconds;
    private Long fileSizeBytes;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    public static StreamResponse fromStream(Stream stream) {
        return StreamResponse.builder()
                .id(stream.getId())
                .userId(stream.getUser().getId())
                .username(stream.getUser().getUsername())
                .title(stream.getTitle())
                .description(stream.getDescription())
                .category(stream.getCategory() != null ?
                        CategoryResponse.fromCategory(stream.getCategory()) : null)
                .status(stream.getStatus())
                .thumbnailUrl(stream.getThumbnailUrl())
                .playbackUrl(stream.getPlaybackUrl())
                .viewerCount(stream.getViewerCount())
                .peakViewerCount(stream.getPeakViewerCount())
                .totalViews(stream.getTotalViews())
                .isRecorded(stream.getIsRecorded())
                .vodUrl(stream.getVodUrl())
                .vodRetentionDays(stream.getVodRetentionDays())
                .deletedAt(stream.getDeletedAt())
                .thumbnailUrls(stream.getThumbnailUrls())
                .durationSeconds(stream.getDurationSeconds())
                .fileSizeBytes(stream.getFileSizeBytes())
                .createdAt(stream.getCreatedAt())
                .startedAt(stream.getStartedAt())
                .endedAt(stream.getEndedAt())
                .build();
    }
}