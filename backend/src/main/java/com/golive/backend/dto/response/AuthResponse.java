package com.golive.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private UserResponse user;
    private String token;
    private String refreshToken;
    private Long expiresIn;

    @Builder.Default
    private String tokenType = "Bearer";
}