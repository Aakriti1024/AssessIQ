package com.assessiq.dto;

import jakarta.validation.constraints.NotBlank;

public record QuestionOptionRequest(

    @NotBlank(message = "Option text is required")
    String optionText,

    boolean correct

) {}