
package com.assessiq.service;

import com.assessiq.dto.CreateQuestionRequest;
import com.assessiq.dto.QuestionOptionRequest;
import com.assessiq.dto.QuestionResponse;
import com.assessiq.entity.Question;
import com.assessiq.entity.QuestionOption;
import com.assessiq.entity.User;
import com.assessiq.repository.QuestionRepository;
import com.assessiq.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    public QuestionService(
            QuestionRepository questionRepository,
            UserRepository userRepository
    ) {
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    // Identify the authenticated user
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Long)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        Long userId = (Long) authentication.getPrincipal();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"
                ));

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Account is inactive"
            );
        }

        return user;
    }

    // Allow only teachers and admins
    private void requireTeacherOrAdmin(User user) {

        if (user.getRole() != User.Role.TEACHER
                && user.getRole() != User.Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only teachers and admins can manage questions"
            );
        }
    }

    // Create an MCQ
    @Transactional
    public QuestionResponse createQuestion(
            CreateQuestionRequest request
    ) {

        User teacher = getCurrentUser();
        requireTeacherOrAdmin(teacher);

        Question.Difficulty difficulty;

        try {
            difficulty = Question.Difficulty.valueOf(
                    request.difficulty()
                            .trim()
                            .toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Difficulty must be EASY, MEDIUM or HARD"
            );
        }

        long correctCount = request.options()
                .stream()
                .filter(QuestionOptionRequest::correct)
                .count();

        if (correctCount != 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Exactly one option must be correct"
            );
        }

        Question question = new Question();

        question.setOrganization(teacher.getOrganization());
        question.setCreatedBy(teacher);
        question.setQuestionText(request.questionText().trim());
        question.setDifficulty(difficulty);
        question.setMarks(request.marks());

        for (QuestionOptionRequest optionRequest : request.options()) {

            QuestionOption option = new QuestionOption();

            option.setOptionText(optionRequest.optionText().trim());
            option.setCorrect(optionRequest.correct());

            question.addOption(option);
        }

        Question savedQuestion =
                questionRepository.saveAndFlush(question);

        return QuestionResponse.fromEntity(savedQuestion);
    }

    // Retrieve questions from the user's organization
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestions() {

        User user = getCurrentUser();
        requireTeacherOrAdmin(user);

        Long organizationId = user.getOrganization().getId();

        return questionRepository
                .findByOrganizationId(organizationId)
                .stream()
                .map(QuestionResponse::fromEntity)
                .toList();
    }

    // Retrieve one question securely
    @Transactional(readOnly = true)
    public QuestionResponse getQuestionById(Long questionId) {

        User user = getCurrentUser();
        requireTeacherOrAdmin(user);

        Long organizationId = user.getOrganization().getId();

        Question question = questionRepository
                .findByIdAndOrganizationId(
                        questionId,
                        organizationId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question not found"
                ));

        return QuestionResponse.fromEntity(question);
    }
}
