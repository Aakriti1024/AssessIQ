
package com.assessiq.controller;

import com.assessiq.dto.SubmitAnswerRequest;
import com.assessiq.service.StudentAnswerService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class StudentAnswerController {

    private final StudentAnswerService studentAnswerService;

    public StudentAnswerController(
            StudentAnswerService studentAnswerService) {
        this.studentAnswerService = studentAnswerService;
    }

    @PostMapping("/{attemptId}/answers")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> saveAnswer(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitAnswerRequest request) {

        Long answerId = studentAnswerService.saveAnswer(
                attemptId, request);

        return ResponseEntity.ok(Map.of(
                "message", "Answer saved successfully",
                "answerId", answerId,
                "attemptId", attemptId
        ));
    }
}
