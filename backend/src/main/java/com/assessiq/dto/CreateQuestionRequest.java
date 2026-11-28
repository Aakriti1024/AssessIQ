package com.assessiq.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CreateQuestionRequest(

    @NotBlank(message = "Question text is required")
    String questionText,

    @NotNull(message = "Difficulty is required")
    String difficulty,

    @NotNull(message = "Marks are required")
    @Min(value = 1, message = "Marks must be at least 1")
    Integer marks,

    @NotNull(message = "Options are required")
    @Size(min = 2, max = 6,
          message = "An MCQ must have between 2 and 6 options")
    List<@NotNull @Valid QuestionOptionRequest> options

) {}
