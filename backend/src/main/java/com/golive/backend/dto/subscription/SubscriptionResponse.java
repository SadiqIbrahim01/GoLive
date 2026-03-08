package com.golive.backend.dto.subscription;

import com.golive.backend.domain.subscription.Subscription;
import com.golive.backend.domain.subscription.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {

    private Long id;
    private Long userId;
    private String username;
    private Long tierId;
    private String tierName;
    private String creatorUsername;
    private BigDecimal price;
    private SubscriptionStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime currentPeriodStart;
    private LocalDateTime currentPeriodEnd;
    private LocalDateTime canceledAt;
    private Boolean cancelAtPeriodEnd;
    private Boolean isActive;
    private LocalDateTime createdAt;

    public static SubscriptionResponse fromEntity(Subscription subscription) {
        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .username(subscription.getUser().getUsername())
                .tierId(subscription.getTier().getId())
                .tierName(subscription.getTier().getName())
                .creatorUsername(subscription.getTier().getCreator().getUsername())
                .price(subscription.getPrice())
                .status(subscription.getStatus())
                .startedAt(subscription.getStartedAt())
                .currentPeriodStart(subscription.getCurrentPeriodStart())
                .currentPeriodEnd(subscription.getCurrentPeriodEnd())
                .canceledAt(subscription.getCanceledAt())
                .cancelAtPeriodEnd(subscription.getCancelAtPeriodEnd())
                .isActive(subscription.isActive())
                .createdAt(subscription.getCreatedAt())
                .build();
    }
}