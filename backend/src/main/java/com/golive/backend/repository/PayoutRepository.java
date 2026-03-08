package com.golive.backend.repository;

import com.golive.backend.domain.payment.Payout;
import com.golive.backend.domain.payment.PayoutStatus;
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
public interface PayoutRepository extends JpaRepository<Payout, Long> {

    Page<Payout> findByUserIdOrderByRequestedAtDesc(Long userId, Pageable pageable);

    Page<Payout> findByStatusOrderByRequestedAtDesc(PayoutStatus status, Pageable pageable);

    List<Payout> findByStatusOrderByRequestedAtAsc(PayoutStatus status);

    List<Payout> findByStatusAndRequestedAtBefore(PayoutStatus status, LocalDateTime before);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payout p " +
            "WHERE p.user.id = :userId AND p.status = 'COMPLETED'")
    BigDecimal calculateTotalPayouts(@Param("userId") Long userId);

    long countByUserIdAndStatus(Long userId, PayoutStatus status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payout p " +
            "WHERE p.user.id = :userId AND p.status IN ('PENDING', 'PROCESSING')")
    BigDecimal calculatePendingPayoutsAmount(@Param("userId") Long userId);

    Payout findByStripePayoutId(String stripePayoutId);

    Payout findByCryptoTxHash(String cryptoTxHash);

    @Query("SELECT p FROM Payout p WHERE p.status = 'PENDING' ORDER BY p.requestedAt ASC")
    List<Payout> findAllPendingPayouts();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payout p WHERE p.status IN ('PENDING', 'PROCESSING')")
    BigDecimal calculateTotalPendingAmount();
}