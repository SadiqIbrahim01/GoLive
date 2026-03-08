package com.golive.backend.repository;

import com.golive.backend.domain.payment.Transaction;
import com.golive.backend.domain.payment.TransactionStatus;
import com.golive.backend.domain.payment.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByStripePaymentIntentId(String paymentIntentId);

    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    Page<Transaction> findByUserIdAndType(Long userId, TransactionType type, Pageable pageable);

    Page<Transaction> findByUserIdAndStatus(Long userId, TransactionStatus status, Pageable pageable);

    List<Transaction> findByUserIdAndStatusAndCreatedAtAfter(
            Long userId, TransactionStatus status, LocalDateTime after);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.status = 'SUCCEEDED' AND t.refunded = false")
    Double sumSuccessfulTransactionsByUserId(Long userId);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.type = :type AND t.status = 'SUCCEEDED' ORDER BY t.createdAt DESC")
    Page<Transaction> findSuccessfulTransactionsByUserAndType(Long userId, TransactionType type, Pageable pageable);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = :status AND t.createdAt > :since")
    Long countByStatusSince(TransactionStatus status, LocalDateTime since);
}