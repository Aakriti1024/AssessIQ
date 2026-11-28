package com.assessiq.service;

import com.assessiq.entity.*;
import com.assessiq.repository.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdaptiveQuestionSelectionService {

    private final ExamAttemptRepository attemptRepository;
    private final StudentAnswerRepository answerRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final AdaptiveQuestionDeliveryRepository deliveryRepository;
    private final AdaptiveQuestionService adaptiveQuestionService;

    public AdaptiveQuestionSelectionService(
            ExamAttemptRepository attemptRepository,
            StudentAnswerRepository answerRepository,
            AssessmentQuestionRepository assessmentQuestionRepository,
            AdaptiveQuestionDeliveryRepository deliveryRepository,
            AdaptiveQuestionService adaptiveQuestionService) {

        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.deliveryRepository = deliveryRepository;
        this.adaptiveQuestionService = adaptiveQuestionService;
    }

    @Transactional
    public Map<String, Object> getNextQuestion(Long attemptId) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null ||
                !(auth.getPrincipal() instanceof Long)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        Long studentId = (Long) auth.getPrincipal();

        ExamAttempt attempt = attemptRepository.findById(attemptId)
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
                    "Exam is not in progress");
        }

        Assessment assessment = attempt.getAssessment();
        LocalDateTime now = LocalDateTime.now();

        if (assessment.getStatus() != Assessment.Status.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Assessment is unavailable");
        }

        if (assessment.getStartTime() != null &&
                now.isBefore(assessment.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Assessment has not started");
        }

        if (assessment.getEndTime() != null &&
                !now.isBefore(assessment.getEndTime())) {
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

        List<AssessmentQuestion> assessmentQuestions =
                assessmentQuestionRepository
                        .findByAssessmentIdOrderByQuestionOrderAsc(
                                assessment.getId());

        List<StudentAnswer> answers =
                answerRepository.findByAttemptId(attemptId);

        Set<Long> answeredQuestionIds = answers.stream()
                .map(answer -> answer.getQuestion().getId())
                .collect(Collectors.toSet());

        // Always return the current unanswered delivered question first.
        Optional<AdaptiveQuestionDelivery> pendingDelivery =
                deliveryRepository
                        .findFirstByAttemptIdAndAnsweredAtIsNullOrderByDeliveryOrderAsc(
                                attemptId);

        if (pendingDelivery.isPresent()) {
            Question pendingQuestion =
                    pendingDelivery.get().getQuestion();

            if (!answeredQuestionIds.contains(pendingQuestion.getId())) {
                return buildResponse(attemptId, pendingQuestion);
            }

            pendingDelivery.get().setAnsweredAt(now);
            deliveryRepository.save(pendingDelivery.get());
        }

        List<AdaptiveQuestionDelivery> deliveries =
                deliveryRepository
                        .findByAttemptIdOrderByDeliveryOrderAsc(attemptId);

        Set<Long> deliveredQuestionIds = deliveries.stream()
                .map(delivery -> delivery.getQuestion().getId())
                .collect(Collectors.toSet());

        List<Question> remainingQuestions = assessmentQuestions.stream()
                .map(AssessmentQuestion::getQuestion)
                .filter(question ->
                        !answeredQuestionIds.contains(question.getId()))
                .filter(question ->
                        !deliveredQuestionIds.contains(question.getId()))
                .collect(Collectors.toList());

        if (remainingQuestions.isEmpty()) {
            Map<String, Object> done = new HashMap<>();
            done.put("message", "All assessment questions answered or delivered");
            done.put("completed", true);
            return done;
        }

        Question.Difficulty targetDifficulty = Question.Difficulty.MEDIUM;

        if (!answers.isEmpty()) {

            Map<Long, Question> assessmentQuestionMap =
                    assessmentQuestions.stream()
                            .map(AssessmentQuestion::getQuestion)
                            .collect(Collectors.toMap(
                                    Question::getId,
                                    question -> question,
                                    (first, second) -> first
                            ));

            StudentAnswer lastAnswer = answers.stream()
                    .filter(answer -> answer.getAnsweredAt() != null)
                    .max(Comparator.comparing(StudentAnswer::getAnsweredAt))
                    .orElse(answers.get(answers.size() - 1));

            Question previousQuestion =
                    assessmentQuestionMap.get(
                            lastAnswer.getQuestion().getId());

            if (previousQuestion != null) {
                boolean isCorrect = Boolean.TRUE.equals(
                        lastAnswer.getSelectedOption().getCorrect());

                targetDifficulty =
                        adaptiveQuestionService.calculateNextDifficulty(
                                previousQuestion.getDifficulty(),
                                isCorrect
                        );
            }
        }

        Question.Difficulty finalDifficulty = targetDifficulty;

        Optional<Question> matchingQuestion = remainingQuestions.stream()
                .filter(question ->
                        question.getDifficulty() == finalDifficulty)
                .findFirst();

        Question selectedQuestion = matchingQuestion
                .orElse(remainingQuestions.get(0));

        // Another concurrent request may have already delivered this question.
        Optional<AdaptiveQuestionDelivery> existing =
                deliveryRepository.findByAttemptIdAndQuestionId(
                        attemptId, selectedQuestion.getId());

        if (existing.isPresent()) {
            return buildResponse(attemptId, existing.get().getQuestion());
        }

        // Re-check pending in case a parallel request delivered first.
        Optional<AdaptiveQuestionDelivery> latestPending =
                deliveryRepository
                        .findFirstByAttemptIdAndAnsweredAtIsNullOrderByDeliveryOrderAsc(
                                attemptId);

        if (latestPending.isPresent()
                && !answeredQuestionIds.contains(
                        latestPending.get().getQuestion().getId())) {
            return buildResponse(
                    attemptId, latestPending.get().getQuestion());
        }

        int nextOrder = deliveries.stream()
                .mapToInt(AdaptiveQuestionDelivery::getDeliveryOrder)
                .max()
                .orElse(0) + 1;

        AdaptiveQuestionDelivery delivery =
                new AdaptiveQuestionDelivery();

        delivery.setAttempt(attempt);
        delivery.setQuestion(selectedQuestion);
        delivery.setDeliveryOrder(nextOrder);
        delivery.setDeliveredAt(now);

        try {
            deliveryRepository.saveAndFlush(delivery);
        } catch (DataIntegrityViolationException ex) {
            AdaptiveQuestionDelivery recovered = deliveryRepository
                    .findByAttemptIdAndQuestionId(
                            attemptId, selectedQuestion.getId())
                    .or(() -> deliveryRepository
                            .findFirstByAttemptIdAndAnsweredAtIsNullOrderByDeliveryOrderAsc(
                                    attemptId))
                    .orElseThrow(() -> ex);

            return buildResponse(attemptId, recovered.getQuestion());
        }

        return buildResponse(attemptId, selectedQuestion);
    }

    private Map<String, Object> buildResponse(
            Long attemptId,
            Question selectedQuestion) {

        List<QuestionOption> shuffledOptions =
                new ArrayList<>(selectedQuestion.getOptions());
        Collections.shuffle(shuffledOptions);

        List<Map<String, Object>> options = new ArrayList<>();

        for (QuestionOption option : shuffledOptions) {

            Map<String, Object> optionData = new HashMap<>();
            optionData.put("optionId", option.getId());
            optionData.put("optionText", option.getOptionText());

            options.add(optionData);
        }

        Map<String, Object> response = new HashMap<>();

        response.put("completed", false);
        response.put("attemptId", attemptId);
        response.put("questionId", selectedQuestion.getId());
        response.put("questionText", selectedQuestion.getQuestionText());
        response.put("difficulty", selectedQuestion.getDifficulty().name());
        response.put("marks", selectedQuestion.getMarks());
        response.put("options", options);

        return response;
    }
}
