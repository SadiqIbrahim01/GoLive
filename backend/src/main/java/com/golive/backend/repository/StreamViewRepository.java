package com.golive.backend.repository;

import com.golive.backend.domain.stream.StreamView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StreamViewRepository extends JpaRepository<StreamView, Long> {

    @Query("SELECT COUNT(v) FROM StreamView v WHERE v.stream.id = :streamId AND v.stoppedWatchingAt IS NULL")
    long countActiveViewers(@Param("streamId") Long streamId);

    @Query("SELECT SUM(v.watchDurationSeconds) FROM StreamView v WHERE v.stream.id = :streamId")
    Long getTotalWatchTimeSeconds(@Param("streamId") Long streamId);
}