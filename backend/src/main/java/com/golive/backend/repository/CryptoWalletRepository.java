package com.golive.backend.repository;

import com.golive.backend.domain.payment.CryptoWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CryptoWalletRepository extends JpaRepository<CryptoWallet, Long> {

    // Find all wallets for a user
    List<CryptoWallet> findByUserId(Long userId);

    // Find primary wallet for a user on a specific chain
    Optional<CryptoWallet> findByUserIdAndChainAndIsPrimaryTrue(Long userId, String chain);

    // Find wallet by address and chain
    Optional<CryptoWallet> findByChainAndAddress(String chain, String address);

    // Check if wallet address already exists on chain
    boolean existsByChainAndAddress(String chain, String address);

    // Get verified wallets for a user
    List<CryptoWallet> findByUserIdAndVerifiedTrue(Long userId);

    // Count wallets for a user
    long countByUserId(Long userId);
}