package com.golive.backend.dto.payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePaymentIntentRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.50", message = "Minimum amount is $0.50")
    private Double amount;

    @NotNull(message = "Type is required")
    private String type; // DONATION, SUBSCRIPTION, TIP

    private String description;

    private Long streamerId; // For donations/tips

    private Long subscriptionTierId; // For subscriptions
}