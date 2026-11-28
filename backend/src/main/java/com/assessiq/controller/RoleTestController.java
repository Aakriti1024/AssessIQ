package com.assessiq.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class RoleTestController {

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public Map<String, String> admin() {
        return Map.of("message", "Welcome Admin");
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/teacher")
    public Map<String, String> teacher() {
        return Map.of("message", "Welcome Teacher");
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student")
    public Map<String, String> student() {
        return Map.of("message", "Welcome Student");
    }
}