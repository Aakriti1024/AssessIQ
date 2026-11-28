
package com.assessiq.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AttachQuestionRequest(

    @NotNull(message = "Question ID is required")
    Long questionId,

    @NotNull(message = "Question order is required")
    @Min(value = 1, message = "Question order must be at least 1")
    Integer questionOrder

) {}
