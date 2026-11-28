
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ExamAttemptService {

    private final ExamAttemptRepository examAttemptRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;

    public ExamAttemptService(
            ExamAttemptRepository examAttemptRepository,
            AssessmentRepository assessmentRepository,
            UserRepository userRepository) {

        this.examAttemptRepository = examAttemptRepository;
        this.assessmentRepository = assessmentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExamAttempt startAssessment(Long assessmentId) {

        // 1. Identify the authenticated student
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Long)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        Long userId = (Long) authentication.getPrincipal();

        User student = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        if (student.getRole() != User.Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only students can start assessments");
        }

        // 2. Find the assessment
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assessment not found"));

        // 3. Ensure student and assessment belong to same organization
        if (student.getOrganization() == null
                || !student.getOrganization().getId()
                    .equals(assessment.getOrganization().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Assessment not found");
        }

        // 4. Assessment must be published
        if (assessment.getStatus() != Assessment.Status.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assessment is not published");
        }

        // 5. Check assessment availability window
        LocalDateTime now = LocalDateTime.now();

        if (assessment.getStartTime() != null
                && now.isBefore(assessment.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assessment has not started yet");
        }

        if (assessment.getEndTime() != null
                && !now.isBefore(assessment.getEndTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assessment has already ended");
        }

        // 6. No retake after a submitted attempt
        Optional<ExamAttempt> submittedAttempt =
                examAttemptRepository
                    .findFirstByAssessmentIdAndStudentIdAndStatus(
                            assessmentId,
                            student.getId(),
                            ExamAttempt.Status.SUBMITTED);

        if (submittedAttempt.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already submitted this assessment");
        }

        // 7. Resume an existing in-progress attempt
        Optional<ExamAttempt> existingAttempt =
                examAttemptRepository
                    .findFirstByAssessmentIdAndStudentIdAndStatus(
                            assessmentId,
                            student.getId(),
                            ExamAttempt.Status.IN_PROGRESS);

        if (existingAttempt.isPresent()) {
            return existingAttempt.get();
        }

        // 8. Create a new attempt
        ExamAttempt attempt = new ExamAttempt();

        attempt.setAssessment(assessment);
        attempt.setStudent(student);
        attempt.setStatus(ExamAttempt.Status.IN_PROGRESS);
        attempt.setStartedAt(now);
        attempt.setScore(null);

        return examAttemptRepository.save(attempt);
    }
}
