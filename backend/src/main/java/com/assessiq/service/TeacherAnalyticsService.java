
package com.assessiq.service;

import com.assessiq.entity.Assessment;
import com.assessiq.entity.ExamAttempt;
import com.assessiq.entity.User;
import com.assessiq.repository.AssessmentRepository;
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
public class TeacherAnalyticsService {

    private final AssessmentRepository assessmentRepository;
    private final ExamAttemptRepository attemptRepository;
    private final UserRepository userRepository;

    public TeacherAnalyticsService(
            AssessmentRepository assessmentRepository,
            ExamAttemptRepository attemptRepository,
            UserRepository userRepository) {

        this.assessmentRepository = assessmentRepository;
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
    }

    public Map<String, Object> getAssessmentAnalytics(Long assessmentId) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null ||
                !(auth.getPrincipal() instanceof Long)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        Long userId = (Long) auth.getPrincipal();

        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"));

        Assessment assessment = assessmentRepository
                .findById(assessmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assessment not found"));

        boolean sameOrg = assessment.getOrganization().getId()
                .equals(currentUser.getOrganization().getId());

        boolean canView =
                sameOrg && (
                        currentUser.getRole() == User.Role.ADMIN
                                || currentUser.getRole() == User.Role.TEACHER
                );

        if (!canView) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot view this assessment's analytics");
        }

        List<ExamAttempt> attempts =
                attemptRepository.findByAssessmentId(assessmentId);

        int totalAttempts = attempts.size();
        int submittedCount = 0;
        int highestScore = Integer.MIN_VALUE;
        int lowestScore = Integer.MAX_VALUE;
        long totalScore = 0;

        List<Map<String, Object>> studentResults =
                new ArrayList<>();

        int totalMarks = assessment.getTotalMarks();

        for (ExamAttempt attempt : attempts) {

            if (attempt.getStatus() != ExamAttempt.Status.SUBMITTED) {
                continue;
            }

            submittedCount++;

            int score = attempt.getScore() == null
                    ? 0 : attempt.getScore();

            totalScore += score;
            highestScore = Math.max(highestScore, score);
            lowestScore = Math.min(lowestScore, score);

            double percentage = totalMarks > 0
                    ? score * 100.0 / totalMarks
                    : 0.0;

            Map<String, Object> studentResult = new HashMap<>();

            studentResult.put("studentId",
                    attempt.getStudent().getId());
            studentResult.put("attemptId", attempt.getId());
            studentResult.put("score", score);
            studentResult.put("totalMarks", totalMarks);
            studentResult.put("percentage", percentage);
            studentResult.put("submittedAt",
                    attempt.getSubmittedAt());

            studentResults.add(studentResult);
        }

        double averageScore = submittedCount > 0
                ? (double) totalScore / submittedCount
                : 0.0;

        double averagePercentage = totalMarks > 0
                ? averageScore * 100.0 / totalMarks
                : 0.0;

        Map<String, Object> analytics = new HashMap<>();

        analytics.put("assessmentId", assessment.getId());
        analytics.put("assessmentTitle", assessment.getTitle());
        analytics.put("totalMarks", totalMarks);
        analytics.put("totalAttempts", totalAttempts);
        analytics.put("submittedCount", submittedCount);
        analytics.put("inProgressCount",
                totalAttempts - submittedCount);
        analytics.put("averageScore", averageScore);
        analytics.put("averagePercentage", averagePercentage);
        analytics.put("highestScore",
                submittedCount > 0 ? highestScore : null);
        analytics.put("lowestScore",
                submittedCount > 0 ? lowestScore : null);
        analytics.put("studentResults", studentResults);

        return analytics;
    }
}
