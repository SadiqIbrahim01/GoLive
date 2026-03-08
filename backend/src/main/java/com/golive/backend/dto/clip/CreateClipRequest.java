package com.golive.backend.dto.clip;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateClipRequest {

    @NotNull(message = "Stream ID is required")
    private Long streamId;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @NotNull(message = "Start time is required")
    @Min(value = 0, message = "Start time must be 0 or greater")
    private Integer startTime; // Start time in seconds from stream start

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 second")
    @Max(value = 60, message = "Duration must not exceed 60 seconds")
    private Integer duration; // Duration in seconds (max 60)
}