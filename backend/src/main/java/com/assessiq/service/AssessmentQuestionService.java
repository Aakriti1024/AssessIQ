
package com.assessiq.service;

import com.assessiq.dto.AttachQuestionRequest;
import com.assessiq.dto.AssessmentQuestionResponse;
import com.assessiq.entity.Assessment;
import com.assessiq.entity.AssessmentQuestion;
import com.assessiq.entity.Question;
import com.assessiq.entity.User;
import com.assessiq.repository.AssessmentRepository;
import com.assessiq.repository.AssessmentQuestionRepository;
import com.assessiq.repository.QuestionRepository;
import com.assessiq.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AssessmentQuestionService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    public AssessmentQuestionService(
            AssessmentRepository assessmentRepository,
            AssessmentQuestionRepository assessmentQuestionRepository,
            QuestionRepository questionRepository,
            UserRepository userRepository
    ) {
        this.assessmentRepository = assessmentRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    // Identify the authenticated user
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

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

    // Only teachers and admins may manage assessment questions
    private void requireTeacherOrAdmin(User user) {

        if (user.getRole() != User.Role.TEACHER
                && user.getRole() != User.Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only teachers and admins can manage assessment questions"
            );
        }
    }

    // Load an assessment from the user's organization
    private Assessment getAuthorizedAssessment(
            Long assessmentId,
            User user
    ) {

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assessment not found"
                ));

        if (!assessment.getOrganization().getId()
                .equals(user.getOrganization().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Assessment not found"
            );
        }

        return assessment;
    }

    // Attach an existing question to a draft assessment
    @Transactional
    public AssessmentQuestionResponse attachQuestion(
            Long assessmentId,
            AttachQuestionRequest request
    ) {

        User user = getCurrentUser();
        requireTeacherOrAdmin(user);

        Assessment assessment =
                getAuthorizedAssessment(assessmentId, user);

        // Only the creator or an admin can edit the assessment
        if (user.getRole() != User.Role.ADMIN
                && !assessment.getCreatedBy().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot edit another teacher's assessment"
            );
        }

        // Only draft assessments can be modified
        if (assessment.getStatus() != Assessment.Status.DRAFT) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only draft assessments can be modified"
            );
        }

        // Question must belong to the same organization
        Question question = questionRepository
                .findByIdAndOrganizationId(
                        request.questionId(),
                        user.getOrganization().getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question not found"
                ));

        // Prevent duplicate questions
        if (assessmentQuestionRepository
                .existsByAssessmentIdAndQuestionId(
                        assessmentId,
                        question.getId()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Question is already attached to this assessment"
            );
        }

        // Prevent duplicate question positions
        if (assessmentQuestionRepository
                .findByAssessmentIdAndQuestionOrder(
                        assessmentId,
                        request.questionOrder()
                ).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Question order is already occupied"
            );
        }

        AssessmentQuestion mapping = new AssessmentQuestion();

        mapping.setAssessment(assessment);
        mapping.setQuestion(question);
        mapping.setQuestionOrder(request.questionOrder());

        AssessmentQuestion saved =
                assessmentQuestionRepository.saveAndFlush(mapping);

        return AssessmentQuestionResponse.fromEntity(saved);
    }

    // Get all attached questions in order
    @Transactional(readOnly = true)
    public List<AssessmentQuestionResponse> getAssessmentQuestions(
            Long assessmentId
    ) {

        User user = getCurrentUser();
        requireTeacherOrAdmin(user);

        getAuthorizedAssessment(assessmentId, user);

        return assessmentQuestionRepository
                .findByAssessmentIdOrderByQuestionOrderAsc(assessmentId)
                .stream()
                .map(AssessmentQuestionResponse::fromEntity)
                .toList();
    }
}
