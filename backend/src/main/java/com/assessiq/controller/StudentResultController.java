
package com.assessiq.controller;

import com.assessiq.service.StudentResultService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class StudentResultController {

    private final StudentResultService resultService;

    public StudentResultController(
            StudentResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/{attemptId}/result")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> getResult(
            @PathVariable Long attemptId) {

        Map<String, Object> result =
                resultService.getResult(attemptId);

        return ResponseEntity.ok(result);
    }
}
