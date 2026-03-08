package com.golive.backend.service;

import com.golive.backend.domain.payment.SubscriptionTier;
import com.golive.backend.domain.subscription.Subscription;
import com.golive.backend.domain.subscription.SubscriptionStatus;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.subscription.CreateSubscriptionRequest;
import com.golive.backend.dto.subscription.SubscriptionResponse;
import com.golive.backend.exception.BadRequestException;
import com.golive.backend.exception.ResourceNotFoundException;
import com.golive.backend.repository.SubscriptionRepository;
import com.golive.backend.repository.SubscriptionTierRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionTierRepository subscriptionTierRepository;
    private final UserRepository userRepository;

    @Transactional
    public SubscriptionResponse subscribe(Long userId, CreateSubscriptionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SubscriptionTier tier = subscriptionTierRepository.findById(request.getTierId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription tier not found"));

        // Check if tier is active
        if (!tier.getActive()) {
            throw new BadRequestException("This subscription tier is not available");
        }

        // Check if user is trying to subscribe to their own tier
        if (tier.getCreator().getId().equals(userId)) {
            throw new BadRequestException("You cannot subscribe to your own tier");
        }

        // Check if user already has an active subscription to this tier
        LocalDateTime now = LocalDateTime.now();
        subscriptionRepository.findActiveSubscription(userId, tier.getId(), now)
                .ifPresent(existing -> {
                    throw new BadRequestException("You already have an active subscription to this tier");
                });

        // TODO: Process payment (Stripe or crypto)
        // For now, we'll assume payment is successful

        // Create subscription
        LocalDateTime periodStart = now;
        LocalDateTime periodEnd = now.plusMonths(1);

        Subscription subscription = Subscription.builder()
                .user(user)
                .tier(tier)
                .status(SubscriptionStatus.ACTIVE)
                .startedAt(now)
                .currentPeriodStart(periodStart)
                .currentPeriodEnd(periodEnd)
                .cancelAtPeriodEnd(false)
                .price(tier.getPrice())
                .build();

        subscription = subscriptionRepository.save(subscription);

        log.info("💎 New subscription: {} subscribed to {} for ${}/month",
                user.getUsername(), tier.getName(), tier.getPrice());

        // TODO: Send notification to creator
        // TODO: Grant subscriber benefits

        return SubscriptionResponse.fromEntity(subscription);
    }

    @Transactional(readOnly = true)
    public Page<SubscriptionResponse> getUserSubscriptions(Long userId, Pageable pageable) {
        Page<Subscription> subscriptions = subscriptionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable);

        return subscriptions.map(SubscriptionResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<SubscriptionResponse> getCreatorSubscribers(Long creatorId, Pageable pageable) {
        Page<Subscription> subscriptions = subscriptionRepository
                .findByCreatorId(creatorId, pageable);

        return subscriptions.map(SubscriptionResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long subscriptionId, Long userId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        // Check if user owns this subscription or is the creator
        if (!subscription.getUser().getId().equals(userId) &&
                !subscription.getTier().getCreator().getId().equals(userId)) {
            throw new BadRequestException("You don't have access to this subscription");
        }

        return SubscriptionResponse.fromEntity(subscription);
    }

    @Transactional
    public SubscriptionResponse cancelSubscription(Long subscriptionId, Long userId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        // Verify ownership
        if (!subscription.getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only cancel your own subscriptions");
        }

        // Check if already canceled
        if (subscription.getStatus() == SubscriptionStatus.CANCELED ||
                subscription.getStatus() == SubscriptionStatus.EXPIRED) {
            throw new BadRequestException("Subscription is already canceled or expired");
        }

        // Mark for cancellation at period end
        subscription.setStatus(SubscriptionStatus.CANCELED);
        subscription.setCanceledAt(LocalDateTime.now());
        subscription.setCancelAtPeriodEnd(true);

        subscription = subscriptionRepository.save(subscription);

        log.info("❌ Subscription canceled: {} canceled {} (active until {})",
                subscription.getUser().getUsername(),
                subscription.getTier().getName(),
                subscription.getCurrentPeriodEnd());

        return SubscriptionResponse.fromEntity(subscription);
    }

    @Transactional
    public SubscriptionResponse reactivateSubscription(Long subscriptionId, Long userId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        // Verify ownership
        if (!subscription.getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only reactivate your own subscriptions");
        }

        // Check if it's canceled but still in current period
        if (subscription.getStatus() != SubscriptionStatus.CANCELED) {
            throw new BadRequestException("Only canceled subscriptions can be reactivated");
        }

        if (LocalDateTime.now().isAfter(subscription.getCurrentPeriodEnd())) {
            throw new BadRequestException("Subscription period has already ended. Please create a new subscription.");
        }

        // Reactivate
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setCanceledAt(null);
        subscription.setCancelAtPeriodEnd(false);

        subscription = subscriptionRepository.save(subscription);

        log.info("♻️ Subscription reactivated: {} reactivated {}",
                subscription.getUser().getUsername(),
                subscription.getTier().getName());

        return SubscriptionResponse.fromEntity(subscription);
    }

    @Transactional
    public void renewSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        List<Subscription> subscriptionsToRenew = subscriptionRepository
                .findSubscriptionsNeedingRenewal(now);

        for (Subscription subscription : subscriptionsToRenew) {
            try {
                // TODO: Process renewal payment
                // For now, we'll assume successful payment

                // Extend period
                subscription.setCurrentPeriodStart(subscription.getCurrentPeriodEnd());
                subscription.setCurrentPeriodEnd(subscription.getCurrentPeriodEnd().plusMonths(1));

                subscriptionRepository.save(subscription);

                log.info("🔄 Subscription renewed: {} - {}",
                        subscription.getUser().getUsername(),
                        subscription.getTier().getName());

            } catch (Exception e) {
                log.error("Failed to renew subscription {}: {}", subscription.getId(), e.getMessage());
                subscription.setStatus(SubscriptionStatus.PAYMENT_FAILED);
                subscriptionRepository.save(subscription);
            }
        }
    }

    @Transactional
    public void expireSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        List<Subscription> expiredSubscriptions = subscriptionRepository
                .findExpiredSubscriptions(now);

        for (Subscription subscription : expiredSubscriptions) {
            subscription.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(subscription);

            log.info("⏰ Subscription expired: {} - {}",
                    subscription.getUser().getUsername(),
                    subscription.getTier().getName());
        }
    }

    @Transactional(readOnly = true)
    public long getActiveSubscriberCount(Long creatorId) {
        return subscriptionRepository.countActiveSubscribers(creatorId, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public long getActiveSubscriberCountByTier(Long tierId) {
        return subscriptionRepository.countActiveSubscribersByTier(tierId, LocalDateTime.now());
    }
}