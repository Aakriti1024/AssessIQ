
package com.assessiq.dto;

import java.util.List;

public class StudentQuestionResponse {

    private Long questionId;
    private String questionText;
    private String questionType;
    private Integer marks;
    private Integer questionOrder;
    private List<OptionResponse> options;

    public StudentQuestionResponse(
            Long questionId,
            String questionText,
            String questionType,
            Integer marks,
            Integer questionOrder,
            List<OptionResponse> options) {

        this.questionId = questionId;
        this.questionText = questionText;
        this.questionType = questionType;
        this.marks = marks;
        this.questionOrder = questionOrder;
        this.options = options;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getQuestionType() {
        return questionType;
    }

    public Integer getMarks() {
        return marks;
    }

    public Integer getQuestionOrder() {
        return questionOrder;
    }

    public List<OptionResponse> getOptions() {
        return options;
    }

    public static class OptionResponse {

        private Long optionId;
        private String optionText;

        public OptionResponse(Long optionId, String optionText) {
            this.optionId = optionId;
            this.optionText = optionText;
        }

        public Long getOptionId() {
            return optionId;
        }

        public String getOptionText() {
            return optionText;
        }
    }
}
