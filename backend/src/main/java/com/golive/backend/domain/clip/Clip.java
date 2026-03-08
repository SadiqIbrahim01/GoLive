package com.golive.backend.domain.clip;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "clips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Clip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stream_id", nullable = false)
    private Stream stream;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Creator of the clip

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(name = "start_time", nullable = false)
    private Integer startTime; // Start time in seconds from stream start

    @Column(nullable = false)
    private Integer duration; // Duration in seconds (max 60 seconds)

    @Column(name = "clip_url", length = 500)
    private String clipUrl; // URL to the actual clip video file

    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClipStatus status;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        viewCount = 0;
        if (status == null) {
            status = ClipStatus.PROCESSING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Increment view count
     */
    public void incrementViewCount() {
        this.viewCount++;
    }

    /**
     * Mark clip as ready
     */
    public void markAsReady(String clipUrl) {
        this.status = ClipStatus.READY;
        this.clipUrl = clipUrl;
    }

    /**
     * Mark clip as failed
     */
    public void markAsFailed() {
        this.status = ClipStatus.FAILED;
    }

    /**
     * Check if clip is ready to view
     */
    public boolean isReady() {
        return this.status == ClipStatus.READY;
    }
}