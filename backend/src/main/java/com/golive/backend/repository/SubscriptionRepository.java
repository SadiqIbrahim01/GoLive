package com.golive.backend.repository;

import com.golive.backend.domain.subscription.Subscription;
import com.golive.backend.domain.subscription.SubscriptionStatus;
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
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // User's subscriptions
    Page<Subscription> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Subscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);

    // Check if user has active subscription to a tier
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId " +
            "AND s.tier.id = :tierId " +
            "AND (s.status = 'ACTIVE' OR (s.status = 'CANCELED' AND s.currentPeriodEnd > :now))")
    Optional<Subscription> findActiveSubscription(@Param("userId") Long userId,
                                                  @Param("tierId") Long tierId,
                                                  @Param("now") LocalDateTime now);

    // Creator's subscribers
    @Query("SELECT s FROM Subscription s WHERE s.tier.creator.id = :creatorId " +
            "ORDER BY s.createdAt DESC")
    Page<Subscription> findByCreatorId(@Param("creatorId") Long creatorId, Pageable pageable);

    // Count active subscribers for a creator
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.tier.creator.id = :creatorId " +
            "AND (s.status = 'ACTIVE' OR (s.status = 'CANCELED' AND s.currentPeriodEnd > :now))")
    long countActiveSubscribers(@Param("creatorId") Long creatorId,
                                @Param("now") LocalDateTime now);

    // Count active subscribers for a specific tier
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.tier.id = :tierId " +
            "AND (s.status = 'ACTIVE' OR (s.status = 'CANCELED' AND s.currentPeriodEnd > :now))")
    long countActiveSubscribersByTier(@Param("tierId") Long tierId,
                                      @Param("now") LocalDateTime now);

    // Subscriptions needing renewal
    @Query("SELECT s FROM Subscription s WHERE s.status = 'ACTIVE' " +
            "AND s.cancelAtPeriodEnd = false " +
            "AND s.currentPeriodEnd <= :renewalTime")
    List<Subscription> findSubscriptionsNeedingRenewal(@Param("renewalTime") LocalDateTime renewalTime);

    // Expired subscriptions that need status update
    @Query("SELECT s FROM Subscription s WHERE s.status IN ('ACTIVE', 'CANCELED') " +
            "AND s.currentPeriodEnd < :now")
    List<Subscription> findExpiredSubscriptions(@Param("now") LocalDateTime now);

    // Monthly recurring revenue for a creator
    @Query("SELECT COALESCE(SUM(s.price), 0) FROM Subscription s " +
            "WHERE s.tier.creator.id = :creatorId " +
            "AND (s.status = 'ACTIVE' OR (s.status = 'CANCELED' AND s.currentPeriodEnd > :now))")
    java.math.BigDecimal calculateMonthlyRecurringRevenue(@Param("creatorId") Long creatorId,
                                                          @Param("now") LocalDateTime now);

    // Simplified MRR calculation (uses current time)
    @Query("SELECT COALESCE(SUM(s.price), 0) FROM Subscription s " +
            "WHERE s.tier.creator.id = :creatorId " +
            "AND (s.status = 'ACTIVE' OR (s.status = 'CANCELED' AND s.currentPeriodEnd > CURRENT_TIMESTAMP))")
    java.math.BigDecimal calculateMRR(@Param("creatorId") Long creatorId);

    Optional<Subscription> findByStripeSubscriptionId(String stripeSubscriptionId);
}