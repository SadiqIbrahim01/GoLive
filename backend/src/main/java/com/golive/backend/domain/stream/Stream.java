package com.golive.backend.domain.stream;

import com.golive.backend.domain.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "streams")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stream {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, unique = true, name = "stream_key")
    private String streamKey;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StreamStatus status = StreamStatus.OFFLINE;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(name = "playback_url")
    private String playbackUrl;

    @Column(name = "viewer_count")
    @Builder.Default
    private Integer viewerCount = 0;

    @Column(name = "peak_viewer_count")
    @Builder.Default
    private Integer peakViewerCount = 0;

    @Column(name = "total_views")
    @Builder.Default
    private Integer totalViews = 0;

    @Column(name = "is_recorded")
    @Builder.Default
    private Boolean isRecorded = true;

    @Column(name = "vod_url")
    private String vodUrl;

    @Column(name = "vod_retention_days")
    @Builder.Default
    private Integer vodRetentionDays = 30;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "thumbnail_urls", columnDefinition = "TEXT")
    private String thumbnailUrls; // JSON array: ["url1", "url2", "url3"]

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "recording_path", length = 500)
    private String recordingPath;

    @Column(nullable = false, updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = StreamStatus.OFFLINE;
        if (viewerCount == null) viewerCount = 0;
        if (peakViewerCount == null) peakViewerCount = 0;
        if (totalViews == null) totalViews = 0;
        if (isRecorded == null) isRecorded = true;
        if (vodRetentionDays == null) vodRetentionDays = 30;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void goLive() {
        this.status = StreamStatus.LIVE;
        this.startedAt = LocalDateTime.now();
    }

    public void endStream() {
        this.status = StreamStatus.ENDED;
        this.endedAt = LocalDateTime.now();
    }

    public void updateViewerCount(int count) {
        this.viewerCount = count;
        if (count > this.peakViewerCount) {
            this.peakViewerCount = count;
        }
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.deletedAt = null;
    }

    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    public Long getDurationInSeconds() {
        if (startedAt != null && endedAt != null) {
            return java.time.Duration.between(startedAt, endedAt).getSeconds();
        }
        return 0L;
    }

    public boolean shouldBeDeleted(int retentionDays) {
        if (endedAt == null || !isRecorded) {
            return false;
        }
        LocalDateTime expirationDate = endedAt.plusDays(retentionDays);
        return LocalDateTime.now().isAfter(expirationDate);
    }

    public boolean canBeHardDeleted() {
        if (deletedAt == null) {
            return false;
        }
        // Hard delete after 7 days
        LocalDateTime gracePeriodEnd = deletedAt.plusDays(7);
        return LocalDateTime.now().isAfter(gracePeriodEnd);
    }
}