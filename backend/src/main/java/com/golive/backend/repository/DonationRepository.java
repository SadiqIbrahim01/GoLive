package com.golive.backend.repository;

import com.golive.backend.domain.payment.Donation;
import com.golive.backend.domain.payment.DonationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    Page<Donation> findByRecipientIdOrderByCreatedAtDesc(Long recipientId, Pageable pageable);

    Page<Donation> findByDonorIdOrderByCreatedAtDesc(Long donorId, Pageable pageable);

    long countByRecipientIdAndStatus(Long recipientId, DonationStatus status);

    @Query("SELECT COALESCE(SUM(d.creatorAmount), 0) FROM Donation d " +
            "WHERE d.recipient.id = :recipientId AND d.status = 'COMPLETED'")
    BigDecimal calculateTotalEarnings(@Param("recipientId") Long recipientId);

    @Query("SELECT MAX(d.creatorAmount) FROM Donation d " +
            "WHERE d.recipient.id = :recipientId AND d.status = 'COMPLETED'")
    BigDecimal findLargestDonation(@Param("recipientId") Long recipientId);

    @Query(value = "SELECT CAST(d.completed_at AS DATE) as date, " +
            "COALESCE(SUM(d.creator_amount), 0) as amount, " +
            "COUNT(*) as count " +
            "FROM donations d " +
            "WHERE d.recipient_id = :recipientId " +
            "AND d.status = 'COMPLETED' " +
            "AND d.completed_at >= :startDate " +
            "GROUP BY CAST(d.completed_at AS DATE) " +
            "ORDER BY date DESC",
            nativeQuery = true)
    List<Object[]> getDailyRevenue(@Param("recipientId") Long recipientId,
                                   @Param("startDate") LocalDateTime startDate);
}