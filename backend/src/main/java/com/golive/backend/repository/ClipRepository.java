package com.golive.backend.repository;

import com.golive.backend.domain.clip.Clip;
import com.golive.backend.domain.clip.ClipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClipRepository extends JpaRepository<Clip, Long> {

    /**
     * Find clips by stream ID
     */
    @Query("SELECT c FROM Clip c WHERE c.stream.id = :streamId ORDER BY c.createdAt DESC")
    Page<Clip> findByStreamId(@Param("streamId") Long streamId, Pageable pageable);

    /**
     * Find clips by user ID (clips created by user)
     */
    @Query("SELECT c FROM Clip c WHERE c.user.id = :userId ORDER BY c.createdAt DESC")
    Page<Clip> findByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * Find clips by status
     */
    Page<Clip> findByStatus(ClipStatus status, Pageable pageable);

    /**
     * Find ready clips ordered by creation date (recent)
     */
    @Query("SELECT c FROM Clip c WHERE c.status = 'READY' ORDER BY c.createdAt DESC")
    Page<Clip> findRecentClips(Pageable pageable);

    /**
     * Find trending clips (most views in last 7 days)
     */
    @Query("SELECT c FROM Clip c WHERE " +
            "c.status = 'READY' AND " +
            "c.createdAt > :since " +
            "ORDER BY c.viewCount DESC, c.createdAt DESC")
    Page<Clip> findTrendingClips(@Param("since") LocalDateTime since, Pageable pageable);

    /**
     * Find popular clips (all time, by view count)
     */
    @Query("SELECT c FROM Clip c WHERE c.status = 'READY' " +
            "ORDER BY c.viewCount DESC, c.createdAt DESC")
    Page<Clip> findPopularClips(Pageable pageable);

    /**
     * Find clips by streamer (clips from a specific streamer's streams)
     */
    @Query("SELECT c FROM Clip c WHERE " +
            "c.stream.user.id = :streamerId AND " +
            "c.status = 'READY' " +
            "ORDER BY c.createdAt DESC")
    Page<Clip> findByStreamerId(@Param("streamerId") Long streamerId, Pageable pageable);

    /**
     * Search clips by title or description
     */
    @Query("SELECT c FROM Clip c WHERE " +
            "c.status = 'READY' AND " +
            "(LOWER(c.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.stream.title) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "ORDER BY c.viewCount DESC, c.createdAt DESC")
    Page<Clip> searchClips(@Param("query") String query, Pageable pageable);

    /**
     * Count clips by stream
     */
    @Query("SELECT COUNT(c) FROM Clip c WHERE c.stream.id = :streamId")
    long countByStreamId(@Param("streamId") Long streamId);

    /**
     * Count ready clips
     */
    long countByStatus(ClipStatus status);

    /**
     * Find user's clips from a specific stream
     */
    @Query("SELECT c FROM Clip c WHERE " +
            "c.stream.id = :streamId AND " +
            "c.user.id = :userId " +
            "ORDER BY c.createdAt DESC")
    List<Clip> findByStreamIdAndUserId(@Param("streamId") Long streamId,
                                       @Param("userId") Long userId);
}