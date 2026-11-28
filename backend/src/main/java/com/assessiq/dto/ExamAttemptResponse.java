
package com.assessiq.dto;

import com.assessiq.entity.ExamAttempt;
import java.time.LocalDateTime;

public class ExamAttemptResponse {

    private Long id;
    private Long assessmentId;
    private Long studentId;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Integer score;

    public static ExamAttemptResponse fromEntity(ExamAttempt attempt) {

        ExamAttemptResponse response = new ExamAttemptResponse();

        response.id = attempt.getId();
        response.assessmentId = attempt.getAssessment().getId();
        response.studentId = attempt.getStudent().getId();
        response.status = attempt.getStatus().name();
        response.startedAt = attempt.getStartedAt();
        response.submittedAt = attempt.getSubmittedAt();
        response.score = attempt.getScore();

        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Integer getScore() {
        return score;
    }
}

