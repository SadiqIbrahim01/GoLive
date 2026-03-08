package com.golive.backend.controller;

import com.golive.backend.dto.payment.ConnectWalletRequest;
import com.golive.backend.dto.payment.CryptoWalletResponse;
import com.golive.backend.security.UserPrincipal;
import com.golive.backend.service.CryptoWalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class CryptoWalletController {

    private final CryptoWalletService walletService;

    /**
     * Connect a new crypto wallet
     */
    @PostMapping
    public ResponseEntity<CryptoWalletResponse> connectWallet(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody ConnectWalletRequest request) {

        CryptoWalletResponse response = walletService.connectWallet(
                userPrincipal.getId(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all wallets for current user
     */
    @GetMapping
    public ResponseEntity<List<CryptoWalletResponse>> getMyWallets(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        List<CryptoWalletResponse> wallets = walletService.getUserWallets(
                userPrincipal.getId()
        );

        return ResponseEntity.ok(wallets);
    }

    /**
     * Get primary wallet for a specific chain
     */
    @GetMapping("/primary/{chain}")
    public ResponseEntity<CryptoWalletResponse> getPrimaryWallet(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable String chain) {

        CryptoWalletResponse wallet = walletService.getPrimaryWallet(
                userPrincipal.getId(),
                chain
        );

        return ResponseEntity.ok(wallet);
    }

    /**
     * Set a wallet as primary for its chain
     */
    @PutMapping("/{walletId}/primary")
    public ResponseEntity<Void> setPrimaryWallet(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long walletId) {

        walletService.setPrimaryWallet(userPrincipal.getId(), walletId);
        return ResponseEntity.ok().build();
    }

    /**
     * Delete a wallet
     */
    @DeleteMapping("/{walletId}")
    public ResponseEntity<Void> deleteWallet(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long walletId) {

        walletService.deleteWallet(userPrincipal.getId(), walletId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Verify wallet ownership with signature
     */
    @PostMapping("/{walletId}/verify")
    public ResponseEntity<CryptoWalletResponse> verifyWallet(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long walletId,
            @RequestParam String signature) {

        CryptoWalletResponse response = walletService.verifyWallet(
                userPrincipal.getId(),
                walletId,
                signature
        );

        return ResponseEntity.ok(response);
    }
}