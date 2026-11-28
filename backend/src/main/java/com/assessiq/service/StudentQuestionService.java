
package com.assessiq.service;

import com.assessiq.dto.StudentQuestionResponse;
import com.assessiq.entity.Assessment;
import com.assessiq.entity.AssessmentQuestion;
import com.assessiq.entity.ExamAttempt;
import com.assessiq.entity.Question;
import com.assessiq.entity.QuestionOption;
import com.assessiq.entity.User;
import com.assessiq.repository.AssessmentQuestionRepository;
import com.assessiq.repository.ExamAttemptRepository;
import com.assessiq.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentQuestionService {

    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final UserRepository userRepository;

    public StudentQuestionService(
            AssessmentQuestionRepository assessmentQuestionRepository,
            ExamAttemptRepository examAttemptRepository,
            UserRepository userRepository) {

        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.examAttemptRepository = examAttemptRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentQuestionResponse> getQuestions(Long assessmentId) {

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
                        HttpStatus.UNAUTHORIZED, "Student not found"));

        if (student.getRole() != User.Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Students only");
        }

        ExamAttempt attempt = examAttemptRepository
                .findFirstByAssessmentIdAndStudentIdAndStatus(
                        assessmentId,
                        student.getId(),
                        ExamAttempt.Status.IN_PROGRESS)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No active attempt found"));

        Assessment assessment = attempt.getAssessment();

        LocalDateTime now = LocalDateTime.now();

        if (assessment.getStatus() != Assessment.Status.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Assessment unavailable");
        }

        if (assessment.getStartTime() != null
                && now.isBefore(assessment.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Assessment has not started");
        }

        if (assessment.getEndTime() != null
                && !now.isBefore(assessment.getEndTime())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Assessment has ended");
        }

        if (!now.isBefore(attempt.getStartedAt()
                .plusMinutes(assessment.getDurationMinutes()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Attempt time has expired");
        }

        List<AssessmentQuestion> questions =
                assessmentQuestionRepository
                    .findByAssessmentIdOrderByQuestionOrderAsc(assessmentId);

        return questions.stream().map(aq -> {

            Question question = aq.getQuestion();

            List<StudentQuestionResponse.OptionResponse> options =
                    question.getOptions().stream()
                            .map(option ->
                                    new StudentQuestionResponse.OptionResponse(
                                            option.getId(),
                                            option.getOptionText()))
                            .toList();

            return new StudentQuestionResponse(
        question.getId(),
        question.getQuestionText(),
        "MCQ",
        question.getMarks(),
        aq.getQuestionOrder(),
        options
);

        }).toList();
    }
}
