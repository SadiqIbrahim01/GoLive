package com.golive.backend.service;

import com.golive.backend.domain.payment.CryptoCurrency;
import com.golive.backend.domain.payment.Donation;
import com.golive.backend.domain.payment.DonationStatus;
import com.golive.backend.domain.payment.DonationType;
import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.payment.CreateDonationRequest;
import com.golive.backend.dto.payment.DonationResponse;
import com.golive.backend.dto.payment.DonationStatsResponse;
import com.golive.backend.repository.DonationRepository;
import com.golive.backend.repository.StreamRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class DonationService {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final StreamRepository streamRepository;

    @Transactional
    public DonationResponse createDonation(Long donorId, CreateDonationRequest request) {
        User donor = userRepository.findById(donorId)
                .orElseThrow(() -> new RuntimeException("Donor not found"));

        User recipient = userRepository.findById(request.getRecipientId())
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        Stream stream = null;
        if (request.getStreamId() != null) {
            stream = streamRepository.findById(request.getStreamId()).orElse(null);
        }

        // Create donation
        Donation donation = new Donation();
        donation.setDonor(request.getIsAnonymous() ? null : donor);
        donation.setRecipient(recipient);
        donation.setStream(stream);
        donation.setType(DonationType.valueOf(request.getType().toUpperCase()));
        donation.setAmount(request.getAmount());
        donation.setCurrency(request.getCurrency());
        donation.setMessage(request.getMessage());
        donation.setIsAnonymous(request.getIsAnonymous());

        // Set type-specific fields
        if ("CRYPTO".equals(request.getType().toUpperCase())) {
            donation.setTransactionHash(request.getTransactionHash());
            donation.setFromAddress(request.getFromAddress());
            donation.setToAddress(request.getToAddress());
            donation.setChain(request.getChain());

            // FIX: Convert string to CryptoCurrency enum
            if (request.getCryptoCurrency() != null) {
                donation.setCryptoCurrency(CryptoCurrency.valueOf(request.getCryptoCurrency().toUpperCase()));
            }

            donation.setStatus(DonationStatus.PENDING);  // Will verify on-chain
        } else if ("STRIPE".equals(request.getType().toUpperCase())) {
            donation.setStripePaymentIntentId(request.getStripePaymentIntentId());
            donation.setStatus(DonationStatus.PENDING);  // Will confirm via webhook
        }

        // Platform takes 5% for donations (2% for crypto in the future)
        if ("CRYPTO".equals(request.getType().toUpperCase())) {
            donation.setPlatformFeePercentage(new BigDecimal("2.00"));
        } else {
            donation.setPlatformFeePercentage(new BigDecimal("5.00"));
        }

        donation = donationRepository.save(donation);

        return mapToResponse(donation);
    }

    @Transactional
    public DonationResponse confirmDonation(Long donationId) {
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        if (donation.getStatus() != DonationStatus.PENDING) {
            throw new RuntimeException("Donation is not in pending status");
        }

        // Mark as completed
        donation.setStatus(DonationStatus.COMPLETED);
        donation.setCompletedAt(java.time.LocalDateTime.now());

        // Update recipient's balance
        User recipient = donation.getRecipient();
        recipient.setAvailableBalance(
                recipient.getAvailableBalance().add(donation.getCreatorAmount())
        );
        recipient.setTotalEarnings(
                recipient.getTotalEarnings().add(donation.getCreatorAmount())
        );
        userRepository.save(recipient);

        donation = donationRepository.save(donation);

        System.out.println("💰 Donation confirmed: $" + donation.getAmount() +
                " to " + recipient.getUsername() +
                " (Creator receives: $" + donation.getCreatorAmount() + ")");

        return mapToResponse(donation);
    }

    @Transactional(readOnly = true)
    public Page<DonationResponse> getReceivedDonations(Long userId, Pageable pageable) {
        return donationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<DonationResponse> getGivenDonations(Long userId, Pageable pageable) {
        return donationRepository.findByDonorIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public DonationStatsResponse getDonationStats(Long userId) {
        BigDecimal totalAmount = donationRepository.calculateTotalEarnings(userId);
        long totalDonations = donationRepository.countByRecipientIdAndStatus(userId, DonationStatus.COMPLETED);

        BigDecimal averageDonation = totalDonations > 0
                ? totalAmount.divide(new BigDecimal(totalDonations), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return DonationStatsResponse.builder()
                .totalDonations(totalDonations)
                .totalAmount(totalAmount)
                .averageDonation(averageDonation)
                .build();
    }

    private DonationResponse mapToResponse(Donation donation) {
        return DonationResponse.builder()
                .id(donation.getId())
                .donorUsername(donation.getDonor() != null && !donation.getIsAnonymous()
                        ? donation.getDonor().getUsername() : null)
                .recipientUsername(donation.getRecipient().getUsername())
                .streamTitle(donation.getStream() != null ? donation.getStream().getTitle() : null)
                .type(donation.getType().name())
                .status(donation.getStatus().name())
                .amount(donation.getAmount())
                .currency(donation.getCurrency())
                .transactionHash(donation.getTransactionHash())
                .platformFeeAmount(donation.getPlatformFeeAmount())
                .creatorAmount(donation.getCreatorAmount())
                .message(donation.getMessage())
                .isAnonymous(donation.getIsAnonymous())
                .createdAt(donation.getCreatedAt())
                .completedAt(donation.getCompletedAt())
                .build();
    }
}