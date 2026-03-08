package com.golive.backend.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionTierResponse {
    private Long id;
    private Long creatorId;
    private String creatorUsername;
    private String name;
    private String description;
    private BigDecimal price;
    private String currency;
    private Integer durationDays;
    private List<String> benefits;
    private Boolean active;
    private LocalDateTime createdAt;
}