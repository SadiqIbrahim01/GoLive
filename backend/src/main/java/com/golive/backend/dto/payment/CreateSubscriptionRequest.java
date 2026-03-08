package com.golive.backend.dto.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSubscriptionRequest {

    @NotNull(message = "Creator ID is required")
    private Long creatorId;  // Who to subscribe to

    @NotBlank(message = "Subscription tier is required")
    private String tier;  // 'SUPPORTER', 'PREMIUM', 'VIP'

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;  // 'CRYPTO' or 'STRIPE'

    // Crypto-specific
    private Long cryptoWalletId;  // Which wallet to use for crypto payments
    private String transactionHash;  // First month payment tx hash

    // Stripe-specific
    private String stripePaymentMethodId;  // Stripe payment method ID
}