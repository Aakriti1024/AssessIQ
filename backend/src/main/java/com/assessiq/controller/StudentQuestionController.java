
package com.assessiq.controller;

import com.assessiq.dto.StudentQuestionResponse;
import com.assessiq.service.StudentQuestionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
public class StudentQuestionController {

    private final StudentQuestionService studentQuestionService;

    public StudentQuestionController(
            StudentQuestionService studentQuestionService) {
        this.studentQuestionService = studentQuestionService;
    }

    @GetMapping("/{assessmentId}/student/questions")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<StudentQuestionResponse>> getQuestions(
            @PathVariable Long assessmentId) {

        List<StudentQuestionResponse> questions =
                studentQuestionService.getQuestions(assessmentId);

        return ResponseEntity.ok(questions);
    }
}
