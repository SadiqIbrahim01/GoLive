package com.golive.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateStreamRequest {

    @NotBlank(message = "Stream title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private Long categoryId;

    @Min(value = 7, message = "VOD retention must be at least 7 days")
    @Max(value = 365, message = "VOD retention must not exceed 365 days")
    private Integer vodRetentionDays;

    private Boolean isRecorded;
}