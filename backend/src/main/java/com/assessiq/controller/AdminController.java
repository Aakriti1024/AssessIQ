package com.assessiq.controller;

import com.assessiq.service.AdminService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        return ResponseEntity.ok(adminService.getOverview());
    }

    @PostMapping("/teachers/{teacherId}/approve")
    public ResponseEntity<Map<String, Object>> approveTeacher(
            @PathVariable Long teacherId) {
        return ResponseEntity.ok(adminService.approveTeacher(teacherId));
    }

    @PostMapping("/teachers/{teacherId}/reject")
    public ResponseEntity<Map<String, Object>> rejectTeacher(
            @PathVariable Long teacherId) {
        return ResponseEntity.ok(adminService.rejectTeacher(teacherId));
    }
}
