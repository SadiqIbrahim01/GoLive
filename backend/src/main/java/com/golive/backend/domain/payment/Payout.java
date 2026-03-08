package com.golive.backend.domain.payment;

import com.golive.backend.domain.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payouts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Creator requesting payout
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, precision = 20, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayoutStatus status = PayoutStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayoutMethod method;

    // Crypto-specific
    @Column(name = "crypto_wallet_address", length = 200)
    private String cryptoWalletAddress;

    @Column(name = "crypto_chain", length = 50)
    private String cryptoChain;

    @Column(name = "crypto_tx_hash", length = 200)
    private String cryptoTxHash;

    // Stripe/Bank-specific
    @Column(name = "stripe_payout_id", length = 200)
    private String stripePayoutId;

    @Column(name = "bank_account_last4", length = 4)
    private String bankAccountLast4;

    // PayPal-specific
    @Column(name = "paypal_email")
    private String paypalEmail;

    @Column(name = "paypal_transaction_id", length = 200)
    private String paypalTransactionId;

    // Processing
    @Column(name = "requested_at", nullable = false, updatable = false)
    private LocalDateTime requestedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "failed_reason", columnDefinition = "TEXT")
    private String failedReason;

    // Admin notes
    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by")
    private User processedBy;

    @PrePersist
    protected void onCreate() {
        requestedAt = LocalDateTime.now();
    }
}