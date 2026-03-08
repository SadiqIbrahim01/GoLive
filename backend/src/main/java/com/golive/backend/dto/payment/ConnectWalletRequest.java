package com.golive.backend.dto.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ConnectWalletRequest {

    @NotBlank(message = "Chain is required")
    @Pattern(regexp = "ethereum|polygon|solana|binance", message = "Invalid chain")
    private String chain;  // 'ethereum', 'polygon', 'solana', 'binance'

    @NotBlank(message = "Wallet address is required")
    private String address;  // Wallet address (0x... for EVM, base58 for Solana)

    private Boolean isPrimary = false;  // Set as primary wallet for this chain

    // Optional: Signature for verification
    private String signature;  // Signed message to prove ownership

    private String message;  // Message that was signed
}