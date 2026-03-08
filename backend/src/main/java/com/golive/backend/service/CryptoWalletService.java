package com.golive.backend.service;

import com.golive.backend.domain.payment.CryptoWallet;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.payment.ConnectWalletRequest;
import com.golive.backend.dto.payment.CryptoWalletResponse;
import com.golive.backend.repository.CryptoWalletRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CryptoWalletService {

    private final CryptoWalletRepository walletRepository;
    private final UserRepository userRepository;

    @Transactional
    public CryptoWalletResponse connectWallet(Long userId, ConnectWalletRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if wallet already exists
        if (walletRepository.existsByChainAndAddress(request.getChain(), request.getAddress())) {
            throw new RuntimeException("Wallet already connected to another account");
        }

        // If setting as primary, unset other primary wallets on this chain
        if (request.getIsPrimary()) {
            walletRepository.findByUserIdAndChainAndIsPrimaryTrue(userId, request.getChain())
                    .ifPresent(existingPrimary -> {
                        existingPrimary.setIsPrimary(false);
                        walletRepository.save(existingPrimary);
                    });
        }

        // Create new wallet
        CryptoWallet wallet = new CryptoWallet();
        wallet.setUser(user);
        wallet.setChain(request.getChain());
        wallet.setAddress(request.getAddress());
        wallet.setIsPrimary(request.getIsPrimary());
        wallet.setVerified(false);  // TODO: Implement signature verification

        wallet = walletRepository.save(wallet);

        return mapToResponse(wallet);
    }

    @Transactional(readOnly = true)
    public List<CryptoWalletResponse> getUserWallets(Long userId) {
        return walletRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CryptoWalletResponse getPrimaryWallet(Long userId, String chain) {
        return walletRepository.findByUserIdAndChainAndIsPrimaryTrue(userId, chain)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("No primary wallet found for chain: " + chain));
    }

    @Transactional
    public void setPrimaryWallet(Long userId, Long walletId) {
        CryptoWallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (!wallet.getUser().getId().equals(userId)) {
            throw new RuntimeException("Wallet does not belong to user");
        }

        // Unset other primary wallets on this chain
        walletRepository.findByUserIdAndChainAndIsPrimaryTrue(userId, wallet.getChain())
                .ifPresent(existingPrimary -> {
                    existingPrimary.setIsPrimary(false);
                    walletRepository.save(existingPrimary);
                });

        // Set this wallet as primary
        wallet.setIsPrimary(true);
        walletRepository.save(wallet);
    }

    @Transactional
    public void deleteWallet(Long userId, Long walletId) {
        CryptoWallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (!wallet.getUser().getId().equals(userId)) {
            throw new RuntimeException("Wallet does not belong to user");
        }

        walletRepository.delete(wallet);
    }

    @Transactional
    public CryptoWalletResponse verifyWallet(Long userId, Long walletId, String signature) {
        CryptoWallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (!wallet.getUser().getId().equals(userId)) {
            throw new RuntimeException("Wallet does not belong to user");
        }

        // TODO: Implement actual signature verification using Web3j or similar
        // For now, just mark as verified
        wallet.setVerified(true);
        wallet = walletRepository.save(wallet);

        return mapToResponse(wallet);
    }

    private CryptoWalletResponse mapToResponse(CryptoWallet wallet) {
        return CryptoWalletResponse.builder()
                .id(wallet.getId())
                .chain(wallet.getChain())
                .address(wallet.getAddress())
                .isPrimary(wallet.getIsPrimary())
                .verified(wallet.getVerified())
                .createdAt(wallet.getCreatedAt())
                .build();
    }
}