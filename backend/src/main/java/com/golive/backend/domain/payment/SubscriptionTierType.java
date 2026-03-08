package com.golive.backend.domain.payment;

import java.math.BigDecimal;

public enum SubscriptionTierType {  // ← RENAMED
    SUPPORTER("Supporter", new BigDecimal("2.99"), "Support badge, Ad-free viewing"),
    PREMIUM("Premium", new BigDecimal("4.99"), "Everything in Supporter + Custom emotes, Priority chat"),
    VIP("VIP", new BigDecimal("9.99"), "Everything in Premium + VIP badge, Exclusive content, Priority support");

    private final String displayName;
    private final BigDecimal price;
    private final String benefits;

    SubscriptionTierType(String displayName, BigDecimal price, String benefits) {
        this.displayName = displayName;
        this.price = price;
        this.benefits = benefits;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getBenefits() {
        return benefits;
    }
}