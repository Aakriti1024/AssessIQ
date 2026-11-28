
package com.assessiq.controller;

import com.assessiq.service.AdaptiveQuestionSelectionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class AdaptiveQuestionController {

    private final AdaptiveQuestionSelectionService
            adaptiveQuestionSelectionService;

    public AdaptiveQuestionController(
            AdaptiveQuestionSelectionService
                    adaptiveQuestionSelectionService) {

        this.adaptiveQuestionSelectionService =
                adaptiveQuestionSelectionService;
    }

    @GetMapping("/{attemptId}/next-question")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> getNextQuestion(
            @PathVariable Long attemptId) {

        Map<String, Object> response =
                adaptiveQuestionSelectionService
                        .getNextQuestion(attemptId);

        return ResponseEntity.ok(response);
    }
}
