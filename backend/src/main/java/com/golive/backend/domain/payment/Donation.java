package com.golive.backend.domain.payment;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Who gave the donation (can be null for anonymous)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_id")
    private User donor;

    // Who received the donation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    // Optional: Which stream was active when donated
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stream_id")
    private Stream stream;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DonationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DonationStatus status = DonationStatus.PENDING;

    // Amount in smallest unit (cents for USD, wei for ETH, etc.)
    @Column(nullable = false, precision = 20, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String currency;  // 'USD', 'USDC', 'ETH', etc.

    // Crypto-specific fields
    @Enumerated(EnumType.STRING)
    @Column(name = "crypto_currency")
    private CryptoCurrency cryptoCurrency;

    @Column(name = "transaction_hash", length = 200)
    private String transactionHash;  // Blockchain tx hash

    @Column(name = "from_address", length = 200)
    private String fromAddress;

    @Column(name = "to_address", length = 200)
    private String toAddress;

    @Column(length = 50)
    private String chain;  // 'ethereum', 'polygon', 'solana'

    // Stripe-specific fields
    @Column(name = "stripe_payment_intent_id", length = 200)
    private String stripePaymentIntentId;

    @Column(name = "stripe_charge_id", length = 200)
    private String stripeChargeId;

    // Fee calculation (platform takes 2-5%)
    @Column(name = "platform_fee_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal platformFeePercentage = new BigDecimal("5.00");

    @Column(name = "platform_fee_amount", nullable = false, precision = 20, scale = 2)
    private BigDecimal platformFeeAmount;

    @Column(name = "creator_amount", nullable = false, precision = 20, scale = 2)
    private BigDecimal creatorAmount;

    // Optional message from donor
    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "is_anonymous")
    private Boolean isAnonymous = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        calculateFees();
    }

    private void calculateFees() {
        if (amount != null && platformFeePercentage != null) {
            platformFeeAmount = amount.multiply(platformFeePercentage).divide(new BigDecimal("100"));
            creatorAmount = amount.subtract(platformFeeAmount);
        }
    }
}