package com.golive.backend.controller;

import com.golive.backend.domain.payment.Transaction;
import com.golive.backend.domain.payment.TransactionType;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.payment.CreatePaymentIntentRequest;
import com.golive.backend.dto.payment.PaymentIntentResponse;
import com.golive.backend.dto.payment.TransactionResponse;
import com.golive.backend.repository.TransactionRepository;
import com.golive.backend.repository.UserRepository;
import com.golive.backend.service.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final StripeService stripeService;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    /**
     * Create a payment intent (first step in Stripe payment flow)
     */
    @PostMapping("/create-intent")
    public ResponseEntity<PaymentIntentResponse> createPaymentIntent(
            @Valid @RequestBody CreatePaymentIntentRequest request,
            Authentication authentication) throws StripeException {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        TransactionType type = TransactionType.valueOf(request.getType().toUpperCase());

        PaymentIntent intent = stripeService.createPaymentIntent(
                user,
                request.getAmount(),
                type,
                request.getDescription()
        );

        Transaction transaction = stripeService.getTransactionByPaymentIntent(intent.getId());

        return ResponseEntity.ok(PaymentIntentResponse.builder()
                .paymentIntentId(intent.getId())
                .clientSecret(intent.getClientSecret())
                .amount(request.getAmount())
                .currency(intent.getCurrency())
                .status(intent.getStatus())
                .transactionId(transaction.getId())
                .build());
    }

    /**
     * Get user's transaction history
     */
    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Page<Transaction> transactions = transactionRepository.findByUserId(
                user.getId(), PageRequest.of(page, size));

        return ResponseEntity.ok(transactions.map(TransactionResponse::fromTransaction));
    }

    /**
     * Get transaction by ID
     */
    @GetMapping("/transactions/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(
            @PathVariable Long id,
            Authentication authentication) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!transaction.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(TransactionResponse.fromTransaction(transaction));
    }

    /**
     * Request refund (admin or user for their own transactions)
     */
    @PostMapping("/transactions/{id}/refund")
    public ResponseEntity<Map<String, String>> refundTransaction(
            @PathVariable Long id,
            @RequestParam(required = false) Double amount,
            @RequestParam(required = false) String reason,
            Authentication authentication) throws StripeException {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Check authorization (user can refund their own, or admin can refund any)
        if (!transaction.getUser().getId().equals(user.getId())
                && !user.getRole().name().equals("ADMIN")) {
            return ResponseEntity.status(403).build();
        }

        Refund refund = stripeService.processRefund(id, amount, reason);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Refund processed successfully",
                "refundId", refund.getId()
        ));
    }

    /**
     * Get total earnings (for streamers)
     */
    @GetMapping("/earnings")
    public ResponseEntity<Map<String, Object>> getEarnings(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Double total = transactionRepository.sumSuccessfulTransactionsByUserId(user.getId());

        return ResponseEntity.ok(Map.of(
                "totalEarnings", total != null ? total : 0.0,
                "currency", "usd"
        ));
    }
}