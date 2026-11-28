
package com.assessiq.controller;

import com.assessiq.dto.CreateQuestionRequest;
import com.assessiq.dto.QuestionResponse;
import com.assessiq.service.QuestionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    // Create a new MCQ
    @PostMapping
    public ResponseEntity<QuestionResponse> createQuestion(
            @Valid @RequestBody CreateQuestionRequest request
    ) {

        QuestionResponse response =
                questionService.createQuestion(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all questions in the organization's question bank
    @GetMapping
    public ResponseEntity<List<QuestionResponse>> getQuestions() {

        List<QuestionResponse> questions =
                questionService.getQuestions();

        return ResponseEntity.ok(questions);
    }

    // Get a specific question by ID
    @GetMapping("/{id}")
    public ResponseEntity<QuestionResponse> getQuestionById(
            @PathVariable Long id
    ) {

        QuestionResponse question =
                questionService.getQuestionById(id);

        return ResponseEntity.ok(question);
    }
}
