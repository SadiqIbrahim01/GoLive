package com.golive.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StreamWebhookRequest {

    @NotBlank(message = "Stream key is required")
    private String streamKey;
}