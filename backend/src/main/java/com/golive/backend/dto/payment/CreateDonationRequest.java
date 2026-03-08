package com.golive.backend.dto.payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateDonationRequest {

    @NotNull(message = "Recipient ID is required")
    private Long recipientId;  // Creator receiving the donation

    private Long streamId;  // Optional: Stream where donation was made

    @NotBlank(message = "Donation type is required")
    private String type;  // 'CRYPTO' or 'STRIPE'

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Minimum donation is $1.00")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    private String currency;  // 'USD', 'USDC', 'ETH', etc.

    // Crypto-specific fields
    private String cryptoCurrency;  // 'USDC', 'USDT', 'ETH', 'SOL'
    private String transactionHash;  // Blockchain tx hash (for verification)
    private String fromAddress;     // Donor's wallet address
    private String toAddress;       // Creator's wallet address
    private String chain;           // 'ethereum', 'polygon', 'solana'

    // Stripe-specific fields
    private String stripePaymentIntentId;

    @Size(max = 500, message = "Message cannot exceed 500 characters")
    private String message;  // Optional message to creator

    private Boolean isAnonymous = false;  // Hide donor name
}