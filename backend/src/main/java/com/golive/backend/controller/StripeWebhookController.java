package com.golive.backend.controller;

import com.golive.backend.service.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks/stripe")
@RequiredArgsConstructor
public class StripeWebhookController {

    private final StripeService stripeService;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @Value("${stripe.enabled:false}")
    private boolean stripeEnabled;

    /**
     * Handle Stripe webhook events
     *
     * Stripe sends events like:
     * - payment_intent.succeeded
     * - payment_intent.payment_failed
     * - charge.refunded
     */
    @PostMapping
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        if (!stripeEnabled) {
            log.info("⚠️ Stripe webhook received but Stripe is disabled");
            return ResponseEntity.ok("Webhook received (Stripe disabled)");
        }

        Event event;

        try {
            // Verify webhook signature
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);

        } catch (SignatureVerificationException e) {
            log.error("❌ Invalid webhook signature");
            return ResponseEntity.status(400).body("Invalid signature");
        }

        // Handle the event
        try {
            handleEvent(event);
            return ResponseEntity.ok("Webhook processed");

        } catch (Exception e) {
            log.error("❌ Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Webhook processing failed");
        }
    }

    private void handleEvent(Event event) {
        log.info("📨 Stripe webhook: {}", event.getType());

        switch (event.getType()) {
            case "payment_intent.succeeded":
                handlePaymentSuccess(event);
                break;

            case "payment_intent.payment_failed":
                handlePaymentFailure(event);
                break;

            case "payment_intent.canceled":
                handlePaymentCanceled(event);
                break;

            case "charge.refunded":
                handleRefund(event);
                break;

            default:
                log.info("ℹ️ Unhandled event type: {}", event.getType());
        }
    }

    private void handlePaymentSuccess(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);

        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            String paymentIntentId = paymentIntent.getId();
            String chargeId = paymentIntent.getLatestCharge();

            stripeService.confirmPaymentSuccess(paymentIntentId, chargeId);
            log.info("✅ Payment succeeded: {}", paymentIntentId);
        }
    }

    private void handlePaymentFailure(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);

        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            String paymentIntentId = paymentIntent.getId();
            String failureReason = paymentIntent.getLastPaymentError() != null
                    ? paymentIntent.getLastPaymentError().getMessage()
                    : "Unknown error";

            stripeService.markPaymentFailed(paymentIntentId, failureReason);
            log.warn("❌ Payment failed: {} - {}", paymentIntentId, failureReason);
        }
    }

    private void handlePaymentCanceled(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElse(null);

        if (stripeObject instanceof PaymentIntent) {
            PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
            String paymentIntentId = paymentIntent.getId();

            stripeService.markPaymentFailed(paymentIntentId, "Payment canceled");
            log.info("🚫 Payment canceled: {}", paymentIntentId);
        }
    }

    private void handleRefund(Event event) {
        log.info("💸 Refund processed (webhook received)");
        // Transaction already updated by StripeService.processRefund()
    }
}