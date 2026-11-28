
package com.assessiq.controller;

import com.assessiq.service.TeacherAnalyticsService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/assessments")
public class TeacherAnalyticsController {

    private final TeacherAnalyticsService analyticsService;

    public TeacherAnalyticsController(
            TeacherAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/{assessmentId}/analytics")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getAnalytics(
            @PathVariable Long assessmentId) {

        Map<String, Object> analytics =
                analyticsService.getAssessmentAnalytics(assessmentId);

        return ResponseEntity.ok(analytics);
    }
}
