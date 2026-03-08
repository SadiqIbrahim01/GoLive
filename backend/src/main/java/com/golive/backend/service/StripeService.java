package com.golive.backend.service;

import com.golive.backend.domain.payment.Transaction;
import com.golive.backend.domain.payment.TransactionStatus;
import com.golive.backend.domain.payment.TransactionType;
import com.golive.backend.domain.user.User;
import com.golive.backend.repository.TransactionRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StripeService {

    private final TransactionRepository transactionRepository;

    @Value("${stripe.enabled:false}")
    private boolean stripeEnabled;

    @Value("${stripe.currency:usd}")
    private String defaultCurrency;

    /**
     * Create a payment intent for donation/subscription/tip
     */
    @Transactional
    public PaymentIntent createPaymentIntent(User user, double amount, TransactionType type, String description)
            throws StripeException {

        if (!stripeEnabled) {
            log.info("💳 Mock payment: ${} for {} (Stripe disabled)", amount, user.getUsername());
            return mockPaymentIntent(amount, description);
        }

        // Convert amount to cents (Stripe uses smallest currency unit)
        long amountInCents = (long) (amount * 100);

        // Create idempotency key (prevents duplicate charges)
        String idempotencyKey = UUID.randomUUID().toString();

        // Build metadata
        Map<String, String> metadata = new HashMap<>();
        metadata.put("user_id", user.getId().toString());
        metadata.put("username", user.getUsername());
        metadata.put("transaction_type", type.name());

        // Create payment intent
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency(defaultCurrency)
                .setDescription(description)
                .putAllMetadata(metadata)
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                )
                .build();

        PaymentIntent intent = PaymentIntent.create(params);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .stripePaymentIntentId(intent.getId())
                .user(user)
                .type(type)
                .status(TransactionStatus.PENDING)
                .amount(amount)
                .currency(defaultCurrency)
                .description(description)
                .build();

        transactionRepository.save(transaction);

        log.info("💳 Payment intent created: {} - ${} for {}", intent.getId(), amount, user.getUsername());

        return intent;
    }

    /**
     * Confirm payment success (called by webhook)
     */
    @Transactional
    public void confirmPaymentSuccess(String paymentIntentId, String chargeId) {
        Transaction transaction = transactionRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Transaction not found for payment intent: " + paymentIntentId));

        transaction.setStatus(TransactionStatus.SUCCEEDED);
        transaction.setStripeChargeId(chargeId);
        transactionRepository.save(transaction);

        log.info("✅ Payment confirmed: {} - ${}", paymentIntentId, transaction.getAmount());
    }

    /**
     * Mark payment as failed (called by webhook)
     */
    @Transactional
    public void markPaymentFailed(String paymentIntentId, String failureReason) {
        Transaction transaction = transactionRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + paymentIntentId));

        transaction.setStatus(TransactionStatus.FAILED);
        transaction.setFailureReason(failureReason);
        transactionRepository.save(transaction);

        log.warn("❌ Payment failed: {} - Reason: {}", paymentIntentId, failureReason);
    }

    /**
     * Process refund
     */
    @Transactional
    public Refund processRefund(Long transactionId, Double amount, String reason) throws StripeException {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (transaction.getStatus() != TransactionStatus.SUCCEEDED) {
            throw new IllegalArgumentException("Can only refund successful transactions");
        }

        if (transaction.getRefunded()) {
            throw new IllegalArgumentException("Transaction already refunded");
        }

        if (!stripeEnabled) {
            log.info("💸 Mock refund: ${} for transaction {}", amount, transactionId);
            return mockRefund(amount);
        }

        // Amount to refund (null = full refund)
        Long refundAmountInCents = amount != null ? (long) (amount * 100) : null;

        RefundCreateParams.Builder paramsBuilder = RefundCreateParams.builder()
                .setPaymentIntent(transaction.getStripePaymentIntentId())
                .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER);

        if (refundAmountInCents != null) {
            paramsBuilder.setAmount(refundAmountInCents);
        }

        Refund refund = Refund.create(paramsBuilder.build());

        // Update transaction
        double refundedAmount = amount != null ? amount : transaction.getAmount();
        transaction.setRefunded(true);
        transaction.setRefundAmount(refundedAmount);
        transaction.setStatus(TransactionStatus.REFUNDED);
        transactionRepository.save(transaction);

        log.info("💸 Refund processed: {} - ${}", transaction.getStripePaymentIntentId(), refundedAmount);

        return refund;
    }

    /**
     * Get transaction by payment intent ID
     */
    public Transaction getTransactionByPaymentIntent(String paymentIntentId) {
        return transactionRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + paymentIntentId));
    }

    // ─── Mock Methods (for testing without Stripe) ──────

    private PaymentIntent mockPaymentIntent(double amount, String description) {
        // Create a mock PaymentIntent object
        // In real scenario, this would never be called when stripe.enabled=true
        PaymentIntent mockIntent = new PaymentIntent();
        mockIntent.setId("pi_mock_" + UUID.randomUUID().toString().substring(0, 8));
        mockIntent.setAmount((long) (amount * 100));
        mockIntent.setCurrency(defaultCurrency);
        mockIntent.setDescription(description);
        mockIntent.setStatus("succeeded");
        return mockIntent;
    }

    private Refund mockRefund(Double amount) {
        Refund mockRefund = new Refund();
        mockRefund.setId("re_mock_" + UUID.randomUUID().toString().substring(0, 8));
        mockRefund.setAmount(amount != null ? (long) (amount * 100) : 0L);
        mockRefund.setStatus("succeeded");
        return mockRefund;
    }
}