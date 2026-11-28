package com.assessiq.controller;

import com.assessiq.service.StudentAttemptHistoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class StudentAttemptHistoryController {

    private final StudentAttemptHistoryService historyService;

    public StudentAttemptHistoryController(
            StudentAttemptHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Map<String, Object>>> getMyAttempts() {
        return ResponseEntity.ok(historyService.getMyAttempts());
    }
}
