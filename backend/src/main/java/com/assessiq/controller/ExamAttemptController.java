
package com.assessiq.controller;

import com.assessiq.dto.ExamAttemptResponse;
import com.assessiq.entity.ExamAttempt;
import com.assessiq.service.ExamAttemptService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assessments")
public class ExamAttemptController {

    private final ExamAttemptService examAttemptService;

    public ExamAttemptController(
            ExamAttemptService examAttemptService) {
        this.examAttemptService = examAttemptService;
    }

    @PostMapping("/{assessmentId}/start")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ExamAttemptResponse> startAssessment(
            @PathVariable Long assessmentId) {

        ExamAttempt attempt =
                examAttemptService.startAssessment(assessmentId);

        ExamAttemptResponse response =
                ExamAttemptResponse.fromEntity(attempt);

        return ResponseEntity.ok(response);
    }
}
