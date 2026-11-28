
package com.assessiq.controller;

import com.assessiq.dto.AttachQuestionRequest;
import com.assessiq.dto.AssessmentQuestionResponse;
import com.assessiq.service.AssessmentQuestionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments/{assessmentId}/questions")
@PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
public class AssessmentQuestionController {

    private final AssessmentQuestionService assessmentQuestionService;

    public AssessmentQuestionController(
            AssessmentQuestionService assessmentQuestionService
    ) {
        this.assessmentQuestionService = assessmentQuestionService;
    }

    // Attach an existing MCQ to an assessment
    @PostMapping
    public ResponseEntity<AssessmentQuestionResponse> attachQuestion(
            @PathVariable Long assessmentId,
            @Valid @RequestBody AttachQuestionRequest request
    ) {

        AssessmentQuestionResponse response =
                assessmentQuestionService.attachQuestion(
                        assessmentId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Retrieve all attached questions in exam order
    @GetMapping
    public ResponseEntity<List<AssessmentQuestionResponse>>
            getAssessmentQuestions(
                    @PathVariable Long assessmentId
            ) {

        List<AssessmentQuestionResponse> questions =
                assessmentQuestionService.getAssessmentQuestions(
                        assessmentId
                );

        return ResponseEntity.ok(questions);
    }
}
