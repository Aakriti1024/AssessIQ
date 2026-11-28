package com.assessiq.service;

import com.assessiq.entity.ExamAttempt;
import com.assessiq.entity.User;
import com.assessiq.repository.ExamAttemptRepository;
import com.assessiq.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentAttemptHistoryService {

    private final ExamAttemptRepository attemptRepository;
    private final UserRepository userRepository;

    public StudentAttemptHistoryService(
            ExamAttemptRepository attemptRepository,
            UserRepository userRepository) {
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
    }

    public List<Map<String, Object>> getMyAttempts() {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof Long)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        Long studentId = (Long) auth.getPrincipal();

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        if (student.getRole() != User.Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Students only");
        }

        List<ExamAttempt> attempts =
                attemptRepository.findByStudentId(studentId);

        List<Map<String, Object>> results = new ArrayList<>();

        for (ExamAttempt attempt : attempts) {
            int totalMarks = attempt.getAssessment().getTotalMarks();
            Integer score = attempt.getScore();
            double percentage = 0.0;

            if (score != null && totalMarks > 0) {
                percentage = score * 100.0 / totalMarks;
            }

            Map<String, Object> row = new HashMap<>();
            row.put("attemptId", attempt.getId());
            row.put("assessmentId", attempt.getAssessment().getId());
            row.put("assessmentTitle", attempt.getAssessment().getTitle());
            row.put("status", attempt.getStatus().name());
            row.put("score", score);
            row.put("totalMarks", totalMarks);
            row.put("percentage", percentage);
            row.put("startedAt", attempt.getStartedAt());
            row.put("submittedAt", attempt.getSubmittedAt());
            row.put("durationMinutes",
                    attempt.getAssessment().getDurationMinutes());

            results.add(row);
        }

        return results;
    }
}
