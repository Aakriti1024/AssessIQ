
package com.assessiq.service;

import com.assessiq.dto.SubmitAnswerRequest;
import com.assessiq.entity.*;
import com.assessiq.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class StudentAnswerService {

    private final StudentAnswerRepository studentAnswerRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final AdaptiveQuestionDeliveryRepository deliveryRepository;

    public StudentAnswerService(
            StudentAnswerRepository studentAnswerRepository,
            ExamAttemptRepository examAttemptRepository,
            AssessmentQuestionRepository assessmentQuestionRepository,
            QuestionOptionRepository questionOptionRepository,
            AdaptiveQuestionDeliveryRepository deliveryRepository) {

        this.studentAnswerRepository = studentAnswerRepository;
        this.examAttemptRepository = examAttemptRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Transactional
    public Long saveAnswer(
            Long attemptId,
            SubmitAnswerRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Long)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        Long studentId = (Long) authentication.getPrincipal();

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam attempt not found"));

        if (!attempt.getStudent().getId().equals(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this attempt");
        }

        if (attempt.getStatus() != ExamAttempt.Status.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assessment already submitted");
        }

        Assessment assessment = attempt.getAssessment();
        LocalDateTime now = LocalDateTime.now();

        if (assessment.getStatus() != Assessment.Status.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Assessment unavailable");
        }

        if (assessment.getStartTime() != null
                && now.isBefore(assessment.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Assessment has not started");
        }

        if (assessment.getEndTime() != null
                && !now.isBefore(assessment.getEndTime())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Assessment has ended");
        }

        if (!now.isBefore(attempt.getStartedAt()
                .plusMinutes(assessment.getDurationMinutes()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Attempt time has expired");
        }

        Long questionId = request.getQuestionId();
        Long selectedOptionId = request.getSelectedOptionId();

        if (questionId == null || selectedOptionId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question ID and option ID are required");
        }

        AssessmentQuestion assessmentQuestion =
                assessmentQuestionRepository
                        .findByAssessmentIdAndQuestionId(
                                assessment.getId(),
                                questionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Question does not belong to assessment"));

        Question question = assessmentQuestion.getQuestion();

        QuestionOption selectedOption =
                questionOptionRepository.findById(selectedOptionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Selected option not found"));

        if (!selectedOption.getQuestion().getId()
                .equals(question.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected option does not belong to question");
        }

        // Adaptive-mode detection for the current implementation.
        boolean adaptiveAttempt =
                deliveryRepository.countByAttemptId(attemptId) > 0;

        Optional<AdaptiveQuestionDelivery> delivery = Optional.empty();

        if (adaptiveAttempt) {

            delivery = deliveryRepository
                    .findByAttemptIdAndQuestionId(attemptId, questionId);

            if (delivery.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "This question was not assigned to your attempt");
            }

            if (delivery.get().getAnsweredAt() != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This adaptive question has already been answered");
            }

            Optional<AdaptiveQuestionDelivery> pending =
                    deliveryRepository
                            .findFirstByAttemptIdAndAnsweredAtIsNullOrderByDeliveryOrderAsc(
                                    attemptId);

            if (pending.isEmpty()
                    || !pending.get().getId().equals(delivery.get().getId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Answer the currently assigned question first");
            }

            if (studentAnswerRepository
                    .findByAttemptIdAndQuestionId(attemptId, questionId)
                    .isPresent()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This adaptive question already has an answer");
            }
        }

        StudentAnswer answer = studentAnswerRepository
                .findByAttemptIdAndQuestionId(attemptId, questionId)
                .orElseGet(StudentAnswer::new);

        answer.setAttempt(attempt);
        answer.setQuestion(question);
        answer.setSelectedOption(selectedOption);

        StudentAnswer savedAnswer =
                studentAnswerRepository.save(answer);

        if (adaptiveAttempt) {
            AdaptiveQuestionDelivery currentDelivery = delivery.get();
            currentDelivery.setAnsweredAt(now);
            deliveryRepository.save(currentDelivery);
        }

        return savedAnswer.getId();
    }
}
