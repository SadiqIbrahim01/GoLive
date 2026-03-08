package com.golive.backend.service;

import com.golive.backend.domain.payment.Payout;
import com.golive.backend.domain.payment.PayoutMethod;
import com.golive.backend.domain.payment.PayoutStatus;
import com.golive.backend.domain.payment.CryptoWallet;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.payment.CreatePayoutRequest;
import com.golive.backend.dto.payment.PayoutResponse;
import com.golive.backend.repository.CryptoWalletRepository;
import com.golive.backend.repository.PayoutRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PayoutService {

    private final PayoutRepository payoutRepository;
    private final UserRepository userRepository;
    private final CryptoWalletRepository walletRepository;

    @Transactional
    public PayoutResponse requestPayout(Long userId, CreatePayoutRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validation checks
        if (request.getAmount().compareTo(user.getMinimumPayoutAmount()) < 0) {
            throw new RuntimeException("Amount below minimum payout: $" + user.getMinimumPayoutAmount());
        }

        if (request.getAmount().compareTo(user.getAvailableBalance()) > 0) {
            throw new RuntimeException("Insufficient balance. Available: $" + user.getAvailableBalance());
        }

        // Check for pending payouts
        long pendingCount = payoutRepository.countByUserIdAndStatus(userId, PayoutStatus.PENDING);
        if (pendingCount > 0) {
            throw new RuntimeException("You already have a pending payout request");
        }

        // Create payout
        Payout payout = new Payout();
        payout.setUser(user);
        payout.setAmount(request.getAmount());
        payout.setMethod(PayoutMethod.valueOf(request.getMethod().toUpperCase()));
        payout.setStatus(PayoutStatus.PENDING);

        // Set method-specific fields
        if ("CRYPTO_WALLET".equals(request.getMethod().toUpperCase())) {
            CryptoWallet wallet = walletRepository.findById(request.getCryptoWalletId())
                    .orElseThrow(() -> new RuntimeException("Wallet not found"));

            if (!wallet.getUser().getId().equals(userId)) {
                throw new RuntimeException("Wallet does not belong to user");
            }

            payout.setCryptoWalletAddress(wallet.getAddress());
            payout.setCryptoChain(wallet.getChain());
        } else if ("PAYPAL".equals(request.getMethod().toUpperCase())) {
            payout.setPaypalEmail(request.getPaypalEmail());
        }

        // Deduct from available balance, add to pending
        user.setAvailableBalance(user.getAvailableBalance().subtract(request.getAmount()));
        user.setPendingBalance(user.getPendingBalance().add(request.getAmount()));
        userRepository.save(user);

        payout = payoutRepository.save(payout);

        System.out.println("💸 Payout requested: $" + request.getAmount() +
                " for " + user.getUsername() +
                " via " + request.getMethod());

        return mapToResponse(payout);
    }

    @Transactional
    public PayoutResponse approvePayout(Long adminId, Long payoutId, String txHash) {
        Payout payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new RuntimeException("Payout not found"));

        if (payout.getStatus() != PayoutStatus.PENDING) {
            throw new RuntimeException("Payout is not in pending status");
        }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // Mark as processing
        payout.setStatus(PayoutStatus.PROCESSING);
        payout.setProcessedBy(admin);
        payout.setProcessedAt(LocalDateTime.now());
        payout.setCryptoTxHash(txHash);

        payout = payoutRepository.save(payout);

        System.out.println("✅ Payout approved by " + admin.getUsername() +
                ": $" + payout.getAmount() + " to " + payout.getUser().getUsername());

        return mapToResponse(payout);
    }

    @Transactional
    public PayoutResponse completePayout(Long payoutId) {
        Payout payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new RuntimeException("Payout not found"));

        if (payout.getStatus() != PayoutStatus.PROCESSING) {
            throw new RuntimeException("Payout is not in processing status");
        }

        // Mark as completed
        payout.setStatus(PayoutStatus.COMPLETED);
        payout.setCompletedAt(LocalDateTime.now());

        // Update user's balances
        User user = payout.getUser();
        user.setPendingBalance(user.getPendingBalance().subtract(payout.getAmount()));
        user.setLifetimePayouts(user.getLifetimePayouts().add(payout.getAmount()));
        userRepository.save(user);

        payout = payoutRepository.save(payout);

        System.out.println("💰 Payout completed: $" + payout.getAmount() +
                " sent to " + user.getUsername());

        return mapToResponse(payout);
    }

    @Transactional(readOnly = true)
    public Page<PayoutResponse> getUserPayouts(Long userId, Pageable pageable) {
        return payoutRepository.findByUserIdOrderByRequestedAtDesc(userId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<PayoutResponse> getPendingPayouts(Pageable pageable) {
        return payoutRepository.findByStatusOrderByRequestedAtDesc(PayoutStatus.PENDING, pageable)
                .map(this::mapToResponse);
    }

    private PayoutResponse mapToResponse(Payout payout) {
        return PayoutResponse.builder()
                .id(payout.getId())
                .username(payout.getUser().getUsername())
                .amount(payout.getAmount())
                .currency(payout.getCurrency())
                .status(payout.getStatus().name())
                .method(payout.getMethod().name())
                .cryptoWalletAddress(payout.getCryptoWalletAddress())
                .cryptoChain(payout.getCryptoChain())
                .cryptoTxHash(payout.getCryptoTxHash())
                .bankAccountLast4(payout.getBankAccountLast4())
                .paypalEmail(payout.getPaypalEmail())
                .requestedAt(payout.getRequestedAt())
                .processedAt(payout.getProcessedAt())
                .completedAt(payout.getCompletedAt())
                .failedReason(payout.getFailedReason())
                .processedByUsername(payout.getProcessedBy() != null
                        ? payout.getProcessedBy().getUsername() : null)
                .adminNotes(payout.getAdminNotes())
                .build();
    }
}