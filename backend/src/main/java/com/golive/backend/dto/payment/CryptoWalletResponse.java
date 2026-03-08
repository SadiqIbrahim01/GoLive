package com.golive.backend.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CryptoWalletResponse {

    private Long id;
    private String chain;
    private String address;
    private Boolean isPrimary;
    private Boolean verified;
    private LocalDateTime createdAt;

    // Helper method to mask address for security (show first 6 and last 4)
    public String getMaskedAddress() {
        if (address == null || address.length() < 10) {
            return address;
        }
        return address.substring(0, 6) + "..." + address.substring(address.length() - 4);
    }
}