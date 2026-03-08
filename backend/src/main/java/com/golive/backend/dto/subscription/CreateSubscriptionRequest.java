package com.golive.backend.dto.subscription;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSubscriptionRequest {

    @NotNull(message = "Tier ID is required")
    private Long tierId;

    private String paymentMethodId;  // Stripe payment method ID (for fiat)

    private String cryptoTxHash;     // Crypto transaction hash (for crypto payment)
}