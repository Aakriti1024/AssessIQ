package com.assessiq.controller;

import com.assessiq.dto.AssessmentResponse;
import com.assessiq.dto.CreateAssessmentRequest;
import com.assessiq.service.AssessmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(
            AssessmentService assessmentService
    ) {
        this.assessmentService = assessmentService;
    }

    // Create assessment - Teacher or Admin only
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<AssessmentResponse> createAssessment(
            @Valid @RequestBody CreateAssessmentRequest request
    ) {

        AssessmentResponse response =
                assessmentService.createAssessment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // View assessments for the current organization
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<List<AssessmentResponse>> getAssessments() {

        List<AssessmentResponse> assessments =
                assessmentService.getAssessments();

        return ResponseEntity.ok(assessments);
    }
    // Publish an assessment
@PatchMapping("/{assessmentId}/publish")
@PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
public ResponseEntity<AssessmentResponse> publishAssessment(
        @PathVariable Long assessmentId
) {

    AssessmentResponse response =
            assessmentService.publishAssessment(assessmentId);

    return ResponseEntity.ok(response);
}
}