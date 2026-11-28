package com.assessiq.service;

import com.assessiq.entity.*;
import com.assessiq.repository.AssessmentQuestionRepository;
import com.assessiq.repository.ExamAttemptRepository;
import com.assessiq.repository.StudentAnswerRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StudentResultService {

    private final ExamAttemptRepository attemptRepository;
    private final StudentAnswerRepository answerRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;

    public StudentResultService(
            ExamAttemptRepository attemptRepository,
            StudentAnswerRepository answerRepository,
            AssessmentQuestionRepository assessmentQuestionRepository) {
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getResult(Long attemptId) {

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
                    "You cannot view another student's result");
        }

        if (attempt.getStatus() != ExamAttempt.Status.SUBMITTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Exam has not been submitted yet");
        }

        Assessment assessment = attempt.getAssessment();
        int totalMarks = assessment.getTotalMarks();
        int score = attempt.getScore() == null ? 0 : attempt.getScore();
        double percentage = totalMarks > 0
                ? (score * 100.0) / totalMarks
                : 0.0;

        Map<Long, StudentAnswer> answersByQuestion =
                answerRepository.findByAttemptId(attemptId).stream()
                        .collect(Collectors.toMap(
                                answer -> answer.getQuestion().getId(),
                                Function.identity(),
                                (first, second) -> first
                        ));

        List<AssessmentQuestion> assessmentQuestions =
                assessmentQuestionRepository
                        .findByAssessmentIdOrderByQuestionOrderAsc(
                                assessment.getId()
                        );

        List<Map<String, Object>> review = new ArrayList<>();
        int correctCount = 0;
        int wrongCount = 0;
        int unansweredCount = 0;

        for (AssessmentQuestion mapping : assessmentQuestions) {
            Question question = mapping.getQuestion();
            StudentAnswer answer = answersByQuestion.get(question.getId());

            QuestionOption correctOption = question.getOptions().stream()
                    .filter(option -> Boolean.TRUE.equals(option.getCorrect()))
                    .findFirst()
                    .orElse(null);

            QuestionOption selectedOption = answer == null
                    ? null
                    : answer.getSelectedOption();

            boolean isCorrect = selectedOption != null
                    && Boolean.TRUE.equals(selectedOption.getCorrect());

            String status;
            if (answer == null) {
                status = "UNANSWERED";
                unansweredCount++;
            } else if (isCorrect) {
                status = "CORRECT";
                correctCount++;
            } else {
                status = "WRONG";
                wrongCount++;
            }

            List<Map<String, Object>> options = new ArrayList<>();
            for (QuestionOption option : question.getOptions()) {
                Map<String, Object> optionData = new HashMap<>();
                optionData.put("optionId", option.getId());
                optionData.put("optionText", option.getOptionText());
                optionData.put("correct", Boolean.TRUE.equals(option.getCorrect()));
                optionData.put(
                        "selected",
                        selectedOption != null
                                && selectedOption.getId().equals(option.getId())
                );
                options.add(optionData);
            }

            Map<String, Object> item = new HashMap<>();
            item.put("questionId", question.getId());
            item.put("questionOrder", mapping.getQuestionOrder());
            item.put("questionText", question.getQuestionText());
            item.put("difficulty", question.getDifficulty().name());
            item.put("marks", question.getMarks());
            item.put("status", status);
            item.put("isCorrect", isCorrect);
            item.put(
                    "marksAwarded",
                    isCorrect ? question.getMarks() : 0
            );
            item.put(
                    "selectedOptionId",
                    selectedOption == null ? null : selectedOption.getId()
            );
            item.put(
                    "selectedOptionText",
                    selectedOption == null ? null : selectedOption.getOptionText()
            );
            item.put(
                    "correctOptionId",
                    correctOption == null ? null : correctOption.getId()
            );
            item.put(
                    "correctOptionText",
                    correctOption == null ? null : correctOption.getOptionText()
            );
            item.put("options", options);

            review.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("attemptId", attempt.getId());
        result.put("assessmentId", assessment.getId());
        result.put("assessmentTitle", assessment.getTitle());
        result.put("studentId", studentId);
        result.put("score", score);
        result.put("totalMarks", totalMarks);
        result.put("percentage", percentage);
        result.put("status", attempt.getStatus().name());
        result.put("submittedAt", attempt.getSubmittedAt());
        result.put("correctCount", correctCount);
        result.put("wrongCount", wrongCount);
        result.put("unansweredCount", unansweredCount);
        result.put("totalQuestions", assessmentQuestions.size());
        result.put("questions", review);

        return result;
    }
}
