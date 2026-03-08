package com.golive.backend.repository;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.stream.StreamStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StreamRepository extends JpaRepository<Stream, Long> {

    // ==================== EXISTING METHODS ====================

    Optional<Stream> findByStreamKey(String streamKey);

    List<Stream> findByUserId(Long userId);

    boolean existsByUserIdAndStatus(Long userId, StreamStatus status);

    Page<Stream> findByStatus(StreamStatus status, Pageable pageable);

    @Query("SELECT s FROM Stream s WHERE s.status = 'LIVE' ORDER BY s.viewerCount DESC")
    Page<Stream> findLiveStreams(Pageable pageable);

    @Query("SELECT s FROM Stream s WHERE s.category.id = :categoryId ORDER BY s.createdAt DESC")
    Page<Stream> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Stream s WHERE s.status = 'LIVE'")
    long countLiveStreams();

    @Query("SELECT s FROM Stream s WHERE s.status = 'LIVE' AND s.category.id = :categoryId")
    Page<Stream> findLiveStreamsByCategory(@Param("categoryId") Long categoryId, Pageable pageable);

    // EXISTING: Paginated version of findByUserId
    @Query("SELECT s FROM Stream s WHERE s.user.id = :userId ORDER BY s.createdAt DESC")
    Page<Stream> findByUserId(@Param("userId") Long userId, Pageable pageable);

    // EXISTING: Find live streams by category with status
    @Query("SELECT s FROM Stream s WHERE s.status = :status AND s.category.id = :categoryId")
    Page<Stream> findByStatusAndCategoryId(@Param("status") StreamStatus status,
                                           @Param("categoryId") Long categoryId,
                                           Pageable pageable);

    // EXISTING: Find live streams by user IDs (for following feed)
    @Query("SELECT s FROM Stream s WHERE s.user.id IN :userIds AND s.status = 'LIVE' ORDER BY s.startedAt DESC")
    Page<Stream> findLiveStreamsByUserIds(@Param("userIds") List<Long> userIds, Pageable pageable);

    // ==================== NEW SEARCH METHODS ====================

    @Query("SELECT s FROM Stream s WHERE " +
            "LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.user.username) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "ORDER BY " +
            "CASE WHEN s.status = 'LIVE' THEN 0 ELSE 1 END, " +
            "s.viewerCount DESC")
    Page<Stream> searchStreams(@Param("query") String query, Pageable pageable);

    @Query("SELECT s FROM Stream s WHERE " +
            "(LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.user.username) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND s.status = 'LIVE' " +
            "ORDER BY s.viewerCount DESC")
    Page<Stream> searchLiveStreams(@Param("query") String query, Pageable pageable);

    @Query("SELECT s FROM Stream s WHERE " +
            "(LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.user.username) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND s.category.id = :categoryId " +
            "ORDER BY " +
            "CASE WHEN s.status = 'LIVE' THEN 0 ELSE 1 END, " +
            "s.viewerCount DESC")
    Page<Stream> searchStreamsByCategory(@Param("query") String query,
                                         @Param("categoryId") Long categoryId,
                                         Pageable pageable);

    @Query("SELECT COUNT(s) FROM Stream s WHERE " +
            "LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.user.username) LIKE LOWER(CONCAT('%', :query, '%'))")
    long countSearchResults(@Param("query") String query);

    // Trending streams (most viewers in last 24 hours)
    @Query("SELECT s FROM Stream s WHERE " +
            "s.status = 'LIVE' AND " +
            "s.startedAt > :since " +
            "ORDER BY s.viewerCount DESC")
    Page<Stream> findTrendingStreams(@Param("since") LocalDateTime since, Pageable pageable);

    // Recently started streams
    @Query("SELECT s FROM Stream s WHERE " +
            "s.status = 'LIVE' " +
            "ORDER BY s.startedAt DESC")
    Page<Stream> findRecentlyStartedStreams(Pageable pageable);

    // FIXED: Popular streams (by total views) - handles NULL and 0 values
    @Query("SELECT s FROM Stream s " +
            "ORDER BY COALESCE(s.totalViews, 0) DESC, s.createdAt DESC")
    Page<Stream> findPopularStreams(Pageable pageable);

    // ==================== VOD METHODS ====================

    // Find all VODs (not deleted)
    Page<Stream> findByStatusAndDeletedAtIsNull(StreamStatus status, Pageable pageable);

    // Find all VODs (including deleted, for cleanup)
    List<Stream> findByStatusAndDeletedAtIsNull(StreamStatus status);

    // Find VODs by user
    Page<Stream> findByUserIdAndStatusAndDeletedAtIsNull(Long userId, StreamStatus status, Pageable pageable);

    // Find VODs by category
    Page<Stream> findByCategoryIdAndStatusAndDeletedAtIsNull(Long categoryId, StreamStatus status, Pageable pageable);

    // Search archived streams
    @Query("SELECT s FROM Stream s WHERE " +
            "(LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.user.username) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND s.status = 'ARCHIVED' " +
            "AND s.deletedAt IS NULL " +
            "ORDER BY s.endedAt DESC")
    Page<Stream> searchArchivedStreams(@Param("query") String query, Pageable pageable);

    // Find deleted VODs by username (within grace period)
    @Query("SELECT s FROM Stream s WHERE " +
            "s.user.username = :username " +
            "AND s.deletedAt IS NOT NULL " +
            "AND s.status = 'ARCHIVED' " +
            "ORDER BY s.deletedAt DESC")
    Page<Stream> findDeletedVodsByUsername(@Param("username") String username, Pageable pageable);

    // Find VODs deleted before a certain date (for hard delete cleanup)
    @Query("SELECT s FROM Stream s WHERE " +
            "s.deletedAt IS NOT NULL " +
            "AND s.deletedAt < :gracePeriodEnd " +
            "AND s.status = 'ARCHIVED'")
    List<Stream> findVodsDeletedBefore(@Param("gracePeriodEnd") LocalDateTime gracePeriodEnd);
}