
package com.assessiq.dto;

import com.assessiq.entity.AssessmentQuestion;

public record AssessmentQuestionResponse(

    Long id,
    Long assessmentId,
    Long questionId,
    Integer questionOrder,
    QuestionResponse question

) {

    public static AssessmentQuestionResponse fromEntity(
            AssessmentQuestion assessmentQuestion
    ) {

        return new AssessmentQuestionResponse(
            assessmentQuestion.getId(),
            assessmentQuestion.getAssessment().getId(),
            assessmentQuestion.getQuestion().getId(),
            assessmentQuestion.getQuestionOrder(),
            QuestionResponse.fromEntity(
                    assessmentQuestion.getQuestion()
            )
        );
    }
}
