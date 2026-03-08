package com.golive.backend.controller;

import com.golive.backend.domain.payment.Transaction;
import com.golive.backend.repository.TransactionRepository;
import com.golive.backend.service.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentConfirmParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * TEST CONTROLLER - For testing Stripe payments without a frontend.
 * DELETE THIS CONTROLLER BEFORE PRODUCTION!
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/test/payments")
@RequiredArgsConstructor
public class PaymentTestController {

    private final TransactionRepository transactionRepository;
    private final StripeService stripeService;

    /**
     * Complete a payment using Stripe test payment method tokens.
     *
     * IMPORTANT: We use test tokens (pm_card_visa, pm_card_mastercard, etc.)
     * instead of raw card numbers because Stripe blocks raw card data for security.
     *
     * Available test tokens:
     * - pm_card_visa: Visa success
     * - pm_card_visa_debit: Visa debit success
     * - pm_card_mastercard: Mastercard success
     * - pm_card_amex: Amex success
     * - pm_card_chargeAfterSuccessfulPayment: Succeeds then gets disputed
     * - pm_card_authenticationRequired: Requires 3D Secure
     * - pm_card_chargeDeclined: Always declined
     * - pm_card_chargeDeclinedInsufficientFunds: Insufficient funds
     */
    @PostMapping("/confirm/{paymentIntentId}")
    public ResponseEntity<Map<String, Object>> confirmPaymentWithTestCard(
            @PathVariable String paymentIntentId,
            @RequestParam(defaultValue = "pm_card_visa") String testToken)
            throws StripeException {

        log.info("🧪 Testing payment confirmation for: {}", paymentIntentId);

        // Find the transaction
        Transaction transaction = transactionRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Retrieve the payment intent
        PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);

        // Confirm with test token
        PaymentIntentConfirmParams confirmParams = PaymentIntentConfirmParams.builder()
                .setPaymentMethod(testToken)
                .setReturnUrl("http://localhost:3000/payment/complete")
                .build();

        intent = intent.confirm(confirmParams);

        // Handle the result
        if ("succeeded".equals(intent.getStatus())) {
            stripeService.confirmPaymentSuccess(paymentIntentId, intent.getLatestCharge());

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "💳 Payment completed successfully! Check your Stripe dashboard.",
                    "paymentIntentId", paymentIntentId,
                    "amount", transaction.getAmount(),
                    "transactionStatus", "SUCCEEDED",
                    "stripeUrl", "https://dashboard.stripe.com/test/payments/" + paymentIntentId
            ));

        } else if ("requires_action".equals(intent.getStatus())) {
            return ResponseEntity.ok(Map.of(
                    "status", "requires_action",
                    "message", "⚠️ This payment requires additional authentication (3D Secure)",
                    "paymentIntentId", paymentIntentId,
                    "nextAction", intent.getNextAction(),
                    "note", "Use pm_card_visa for instant success without 3DS"
            ));

        } else {
            String failureMessage = intent.getLastPaymentError() != null
                    ? intent.getLastPaymentError().getMessage()
                    : "Payment failed: " + intent.getStatus();

            stripeService.markPaymentFailed(paymentIntentId, failureMessage);

            return ResponseEntity.ok(Map.of(
                    "status", "failed",
                    "message", "❌ Payment failed",
                    "paymentIntentId", paymentIntentId,
                    "reason", failureMessage
            ));
        }
    }

    /**
     * View all available Stripe test tokens
     */
    @GetMapping("/test-tokens")
    public ResponseEntity<Map<String, Object>> getTestTokens() {
        return ResponseEntity.ok(Map.of(
                "success", Map.of(
                        "visa", "pm_card_visa",
                        "visaDebit", "pm_card_visa_debit",
                        "mastercard", "pm_card_mastercard",
                        "amex", "pm_card_amex",
                        "description", "All succeed immediately"
                ),
                "failure", Map.of(
                        "declined", "pm_card_chargeDeclined",
                        "insufficientFunds", "pm_card_chargeDeclinedInsufficientFunds",
                        "lostCard", "pm_card_chargeDeclinedLostCard",
                        "stolenCard", "pm_card_chargeDeclinedStolenCard",
                        "description", "All fail with specific error codes"
                ),
                "special", Map.of(
                        "authRequired", "pm_card_authenticationRequired",
                        "disputeLater", "pm_card_chargeAfterSuccessfulPayment",
                        "description", "Requires 3DS or gets disputed later"
                ),
                "usage", "POST /api/v1/test/payments/confirm/{paymentIntentId}?testToken=pm_card_visa",
                "docs", "https://docs.stripe.com/testing#cards"
        ));
    }

    /**
     * Get transaction status
     */
    @GetMapping("/status/{paymentIntentId}")
    public ResponseEntity<Map<String, Object>> getPaymentStatus(@PathVariable String paymentIntentId) {
        Transaction transaction = transactionRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        return ResponseEntity.ok(Map.of(
                "paymentIntentId", paymentIntentId,
                "transactionId", transaction.getId(),
                "status", transaction.getStatus().name(),
                "amount", transaction.getAmount(),
                "type", transaction.getType().name(),
                "refunded", transaction.getRefunded(),
                "created", transaction.getCreatedAt()
        ));
    }
}