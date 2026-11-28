package com.assessiq.dto;

import com.assessiq.entity.Assessment;

import java.time.LocalDateTime;

public record AssessmentResponse(

    Long id,
    String title,
    String description,
    Integer durationMinutes,
    Integer totalMarks,
    String status,
    Long organizationId,
    Long createdBy,
    LocalDateTime startTime,
    LocalDateTime endTime,
    LocalDateTime createdAt

) {

    public static AssessmentResponse fromEntity(
            Assessment assessment
    ) {
        return new AssessmentResponse(
            assessment.getId(),
            assessment.getTitle(),
            assessment.getDescription(),
            assessment.getDurationMinutes(),
            assessment.getTotalMarks(),
            assessment.getStatus().name(),
            assessment.getOrganization().getId(),
            assessment.getCreatedBy().getId(),
            assessment.getStartTime(),
            assessment.getEndTime(),
            assessment.getCreatedAt()
        );
    }
}