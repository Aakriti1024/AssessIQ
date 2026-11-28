package com.assessiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateAssessmentRequest(

    @NotBlank(message = "Assessment title is required")
    @Size(max = 200)
    String title,

    String description,

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    Integer durationMinutes,

    LocalDateTime startTime,

    LocalDateTime endTime

) {}