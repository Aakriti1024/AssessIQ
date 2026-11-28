
package com.assessiq.controller;

import com.assessiq.entity.ExamAttempt;
import com.assessiq.service.ExamSubmissionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class ExamSubmissionController {

    private final ExamSubmissionService submissionService;

    public ExamSubmissionController(
            ExamSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/{attemptId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> submitExam(
            @PathVariable Long attemptId) {

        ExamAttempt attempt = submissionService.submitExam(attemptId);

        Map<String, Object> response = new HashMap<>();

        response.put("message", "Exam submitted successfully");
        response.put("attemptId", attempt.getId());
        response.put("assessmentId", attempt.getAssessment().getId());
        response.put("status", attempt.getStatus().name());
        response.put("score", attempt.getScore());
        response.put("totalMarks",
                attempt.getAssessment().getTotalMarks());
        response.put("submittedAt", attempt.getSubmittedAt());

        return ResponseEntity.ok(response);
    }
}
