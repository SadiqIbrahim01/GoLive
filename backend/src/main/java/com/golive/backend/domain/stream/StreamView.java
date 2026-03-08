package com.golive.backend.domain.stream;

import com.golive.backend.domain.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "stream_views")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StreamView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stream_id", nullable = false)
    private Stream stream;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, name = "started_watching_at")
    private LocalDateTime startedWatchingAt;

    @Column(name = "stopped_watching_at")
    private LocalDateTime stoppedWatchingAt;

    @Column(name = "watch_duration_seconds")
    @Builder.Default
    private Integer watchDurationSeconds = 0;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(nullable = false, name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (startedWatchingAt == null) startedWatchingAt = LocalDateTime.now();
        if (watchDurationSeconds == null) watchDurationSeconds = 0;
    }
}