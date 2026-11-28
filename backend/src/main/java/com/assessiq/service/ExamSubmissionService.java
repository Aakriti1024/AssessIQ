
package com.assessiq.service;

import com.assessiq.entity.*;
import com.assessiq.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExamSubmissionService {

    private final ExamAttemptRepository attemptRepository;
    private final StudentAnswerRepository answerRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;

    public ExamSubmissionService(
            ExamAttemptRepository attemptRepository,
            StudentAnswerRepository answerRepository,
            AssessmentQuestionRepository assessmentQuestionRepository) {

        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
    }

    @Transactional
    public ExamAttempt submitExam(Long attemptId) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof Long)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        Long studentId = (Long) auth.getPrincipal();

        ExamAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Attempt not found"));

        if (!attempt.getStudent().getId().equals(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You do not own this attempt");
        }

        if (attempt.getStatus() != ExamAttempt.Status.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Exam already submitted");
        }

        Assessment assessment = attempt.getAssessment();

        LocalDateTime now = LocalDateTime.now();

        // Allow submit after timer expiry (auto-submit) and after
        // assessment end window — scoring still runs on saved answers.
        // Already-submitted attempts are rejected above.

        List<AssessmentQuestion> questions =
                assessmentQuestionRepository
                        .findByAssessmentIdOrderByQuestionOrderAsc(
                                assessment.getId());

        List<StudentAnswer> answers =
                answerRepository.findByAttemptId(attemptId);

        int totalScore = 0;

        for (AssessmentQuestion assessmentQuestion : questions) {

            Question question = assessmentQuestion.getQuestion();

            for (StudentAnswer answer : answers) {

                if (answer.getQuestion().getId()
                        .equals(question.getId())) {

                    if (Boolean.TRUE.equals(
                            answer.getSelectedOption().getCorrect())) {

                        totalScore += question.getMarks();
                    }

                    break;
                }
            }
        }

        attempt.setScore(totalScore);
        attempt.setStatus(ExamAttempt.Status.SUBMITTED);
        attempt.setSubmittedAt(now);

        return attemptRepository.save(attempt);
    }
}
