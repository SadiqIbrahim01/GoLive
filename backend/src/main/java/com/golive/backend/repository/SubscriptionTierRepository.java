package com.golive.backend.repository;

import com.golive.backend.domain.payment.SubscriptionTier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubscriptionTierRepository extends JpaRepository<SubscriptionTier, Long> {

    /**
     * Find all active tiers for a creator
     */
    Page<SubscriptionTier> findByCreatorIdAndActiveTrue(Long creatorId, Pageable pageable);

    /**
     * Find a specific active tier by ID
     */
    Optional<SubscriptionTier> findByIdAndActiveTrue(Long id);

    /**
     * Count active tiers for a creator
     */
    long countByCreatorIdAndActiveTrue(Long creatorId);
}