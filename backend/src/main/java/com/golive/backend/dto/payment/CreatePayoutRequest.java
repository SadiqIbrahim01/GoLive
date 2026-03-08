package com.golive.backend.dto.payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreatePayoutRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "50.00", message = "Minimum payout is $50.00")
    private BigDecimal amount;

    @NotBlank(message = "Payout method is required")
    private String method;  // 'CRYPTO_WALLET', 'BANK_TRANSFER', 'PAYPAL'

    // Crypto-specific
    private Long cryptoWalletId;  // Which wallet to send to

    // PayPal-specific
    private String paypalEmail;

    // Optional notes
    private String notes;
}