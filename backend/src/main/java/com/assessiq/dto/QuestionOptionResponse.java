package com.assessiq.dto;

import com.assessiq.entity.QuestionOption;

public record QuestionOptionResponse(

    Long id,
    String optionText,
    Boolean correct

) {

    public static QuestionOptionResponse fromEntity(
            QuestionOption option
    ) {
        return new QuestionOptionResponse(
            option.getId(),
            option.getOptionText(),
            option.getCorrect()
        );
    }
}