package com.golive.backend.repository;

import com.golive.backend.domain.tag.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    /**
     * Find tag by name (case-insensitive)
     */
    @Query("SELECT t FROM Tag t WHERE LOWER(t.name) = LOWER(:name)")
    Optional<Tag> findByNameIgnoreCase(@Param("name") String name);

    /**
     * Check if tag exists by name (case-insensitive)
     */
    @Query("SELECT COUNT(t) > 0 FROM Tag t WHERE LOWER(t.name) = LOWER(:name)")
    boolean existsByNameIgnoreCase(@Param("name") String name);

    /**
     * Get all tags ordered by name
     */
    @Query("SELECT t FROM Tag t ORDER BY t.name ASC")
    Page<Tag> findAllOrderedByName(Pageable pageable);

    /**
     * Get trending tags (most used)
     */
    @Query("SELECT t FROM Tag t WHERE t.usageCount > 0 ORDER BY t.usageCount DESC")
    Page<Tag> findTrendingTags(Pageable pageable);

    /**
     * Get popular tags (top N)
     */
    @Query("SELECT t FROM Tag t WHERE t.usageCount > 0 ORDER BY t.usageCount DESC")
    List<Tag> findTopTags(Pageable pageable);

    /**
     * Search tags by name
     */
    @Query("SELECT t FROM Tag t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%')) ORDER BY t.usageCount DESC")
    Page<Tag> searchTags(@Param("query") String query, Pageable pageable);

    /**
     * Get tags used in live streams
     */
    @Query("SELECT DISTINCT t FROM Tag t " +
            "JOIN StreamTag st ON st.tag.id = t.id " +
            "JOIN Stream s ON st.stream.id = s.id " +
            "WHERE s.status = 'LIVE' " +
            "ORDER BY t.usageCount DESC")
    List<Tag> findTagsInLiveStreams(Pageable pageable);

    /**
     * Get unused tags (usage count = 0)
     */
    @Query("SELECT t FROM Tag t WHERE t.usageCount = 0 ORDER BY t.createdAt DESC")
    Page<Tag> findUnusedTags(Pageable pageable);
}