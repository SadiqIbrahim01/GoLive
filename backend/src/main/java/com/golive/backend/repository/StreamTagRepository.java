package com.golive.backend.repository;

import com.golive.backend.domain.tag.StreamTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StreamTagRepository extends JpaRepository<StreamTag, Long> {

    /**
     * Find all tags for a stream
     */
    @Query("SELECT st FROM StreamTag st WHERE st.stream.id = :streamId")
    List<StreamTag> findByStreamId(@Param("streamId") Long streamId);

    /**
     * Find all streams with a specific tag
     */
    @Query("SELECT st FROM StreamTag st WHERE st.tag.id = :tagId")
    List<StreamTag> findByTagId(@Param("tagId") Long tagId);

    /**
     * Check if stream has tag
     */
    @Query("SELECT COUNT(st) > 0 FROM StreamTag st WHERE st.stream.id = :streamId AND st.tag.id = :tagId")
    boolean existsByStreamIdAndTagId(@Param("streamId") Long streamId, @Param("tagId") Long tagId);

    /**
     * Find specific stream-tag association
     */
    @Query("SELECT st FROM StreamTag st WHERE st.stream.id = :streamId AND st.tag.id = :tagId")
    Optional<StreamTag> findByStreamIdAndTagId(@Param("streamId") Long streamId, @Param("tagId") Long tagId);

    /**
     * Delete all tags from a stream
     */
    @Modifying
    @Query("DELETE FROM StreamTag st WHERE st.stream.id = :streamId")
    void deleteByStreamId(@Param("streamId") Long streamId);

    /**
     * Delete specific stream-tag association
     */
    @Modifying
    @Query("DELETE FROM StreamTag st WHERE st.stream.id = :streamId AND st.tag.id = :tagId")
    void deleteByStreamIdAndTagId(@Param("streamId") Long streamId, @Param("tagId") Long tagId);

    /**
     * Count streams with a specific tag
     */
    @Query("SELECT COUNT(st) FROM StreamTag st WHERE st.tag.id = :tagId")
    long countByTagId(@Param("tagId") Long tagId);
}