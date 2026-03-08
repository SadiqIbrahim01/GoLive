package com.golive.backend.repository;

import com.golive.backend.domain.stream.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    Page<ChatMessage> findByStreamIdAndIsDeletedFalse(Long streamId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM ChatMessage c WHERE c.stream.id = :streamId AND c.isDeleted = false")
    long countActiveMessagesByStreamId(Long streamId);

    @Query("SELECT COUNT(c) FROM ChatMessage c WHERE c.user.id = :userId AND c.stream.id = :streamId AND c.isDeleted = false AND c.createdAt > :since")
    long countRecentMessagesByUser(Long userId, Long streamId, java.time.LocalDateTime since);
}