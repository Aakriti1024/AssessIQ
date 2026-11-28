package com.assessiq.service;

import com.assessiq.dto.AssessmentResponse;
import com.assessiq.dto.CreateAssessmentRequest;
import com.assessiq.entity.Assessment;
import com.assessiq.entity.User;
import com.assessiq.repository.AssessmentRepository;
import com.assessiq.repository.UserRepository;
import com.assessiq.entity.AssessmentQuestion;
import com.assessiq.repository.AssessmentQuestionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AssessmentService {
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;

    public AssessmentService(
        AssessmentRepository assessmentRepository,
        UserRepository userRepository,
        AssessmentQuestionRepository assessmentQuestionRepository
) {
    this.assessmentRepository = assessmentRepository;
    this.userRepository = userRepository;
    this.assessmentQuestionRepository = assessmentQuestionRepository;
}

    // Get the currently authenticated user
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

    // Create a new assessment
    @Transactional
    public AssessmentResponse createAssessment(
            CreateAssessmentRequest request
    ) {

        User teacher = getCurrentUser();

        if (teacher.getRole() != User.Role.TEACHER
                && teacher.getRole() != User.Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only teachers and admins can create assessments"
            );
        }

        if (request.startTime() != null
                && request.endTime() != null
                && !request.endTime().isAfter(request.startTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time"
            );
        }

        Assessment assessment = new Assessment();

        assessment.setOrganization(teacher.getOrganization());
        assessment.setCreatedBy(teacher);
        assessment.setTitle(request.title().trim());
        assessment.setDescription(request.description());
        assessment.setDurationMinutes(request.durationMinutes());
        assessment.setTotalMarks(0);
        assessment.setStatus(Assessment.Status.DRAFT);
        assessment.setStartTime(request.startTime());
        assessment.setEndTime(request.endTime());

        Assessment savedAssessment =
                assessmentRepository.saveAndFlush(assessment);

        return AssessmentResponse.fromEntity(savedAssessment);
    }

    // Get all assessments belonging to the user's organization
    @Transactional(readOnly = true)
    public List<AssessmentResponse> getAssessments() {

        User currentUser = getCurrentUser();

        Long organizationId =
                currentUser.getOrganization().getId();

        return assessmentRepository
                .findByOrganizationId(organizationId)
                .stream()
                .filter(assessment ->
                        currentUser.getRole() != User.Role.STUDENT
                        || assessment.getStatus()
                           == Assessment.Status.PUBLISHED)
                .map(AssessmentResponse::fromEntity)
                .toList();
    }
    // Publish a draft assessment
@Transactional
public AssessmentResponse publishAssessment(Long assessmentId) {

    User currentUser = getCurrentUser();

    // Only teachers and admins can publish
    if (currentUser.getRole() != User.Role.TEACHER
            && currentUser.getRole() != User.Role.ADMIN) {

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only teachers and admins can publish assessments"
        );
    }

    // Find the assessment
    Assessment assessment = assessmentRepository
            .findById(assessmentId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Assessment not found"
            ));

    // Prevent cross-organization access
    if (!assessment.getOrganization().getId()
            .equals(currentUser.getOrganization().getId())) {

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Assessment not found"
        );
    }

    // Only the creator or admin can publish
    if (currentUser.getRole() != User.Role.ADMIN
            && !assessment.getCreatedBy().getId()
                    .equals(currentUser.getId())) {

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You cannot publish another teacher's assessment"
        );
    }

    // Assessment must be a draft
    if (assessment.getStatus() != Assessment.Status.DRAFT) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only draft assessments can be published"
        );
    }

    // Retrieve attached questions
    List<AssessmentQuestion> questions =
            assessmentQuestionRepository
                    .findByAssessmentIdOrderByQuestionOrderAsc(
                            assessmentId
                    );

    if (questions.isEmpty()) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot publish an assessment without questions"
        );
    }

    // Calculate total marks
    int totalMarks = questions.stream()
            .mapToInt(aq -> aq.getQuestion().getMarks())
            .sum();

    assessment.setTotalMarks(totalMarks);
    assessment.setStatus(Assessment.Status.PUBLISHED);

    Assessment saved = assessmentRepository.saveAndFlush(assessment);

    return AssessmentResponse.fromEntity(saved);
}
}