package com.assessiq.dto;

import com.assessiq.entity.Question;

import java.time.LocalDateTime;
import java.util.List;

public record QuestionResponse(

    Long id,
    String questionText,
    String difficulty,
    Integer marks,
    Long organizationId,
    Long createdBy,
    List<QuestionOptionResponse> options,
    LocalDateTime createdAt

) {

    public static QuestionResponse fromEntity(
            Question question
    ) {

        return new QuestionResponse(
            question.getId(),
            question.getQuestionText(),
            question.getDifficulty().name(),
            question.getMarks(),
            question.getOrganization().getId(),
            question.getCreatedBy().getId(),
            question.getOptions()
                    .stream()
                    .map(QuestionOptionResponse::fromEntity)
                    .toList(),
            question.getCreatedAt()
        );
    }
}