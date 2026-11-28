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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final AssessmentRepository assessmentRepository;
    private final ExamAttemptRepository attemptRepository;

    public AdminService(
            UserRepository userRepository,
            AssessmentRepository assessmentRepository,
            ExamAttemptRepository attemptRepository) {
        this.userRepository = userRepository;
        this.assessmentRepository = assessmentRepository;
        this.attemptRepository = attemptRepository;
    }

    private User requireAdmin() {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof Long)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        User user = userRepository.findById((Long) auth.getPrincipal())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        if (user.getRole() != User.Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }

        return user;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOverview() {
        User admin = requireAdmin();
        Long orgId = admin.getOrganization().getId();

        List<User> teachers =
                userRepository.findByOrganizationIdAndRole(orgId, User.Role.TEACHER);
        List<User> students =
                userRepository.findByOrganizationIdAndRole(orgId, User.Role.STUDENT);
        List<User> pendingTeachers =
                userRepository.findByOrganizationIdAndRoleAndApprovalStatus(
                        orgId, User.Role.TEACHER, User.ApprovalStatus.PENDING);
        List<Assessment> assessments =
                assessmentRepository.findByOrganizationId(orgId);

        int published = 0;
        for (Assessment assessment : assessments) {
            if (assessment.getStatus() == Assessment.Status.PUBLISHED) {
                published++;
            }
        }

        List<ExamAttempt> allAttempts = new ArrayList<>();
        for (Assessment assessment : assessments) {
            allAttempts.addAll(attemptRepository.findByAssessmentId(assessment.getId()));
        }

        long submitted = allAttempts.stream()
                .filter(a -> a.getStatus() == ExamAttempt.Status.SUBMITTED)
                .count();

        Map<String, Object> overview = new HashMap<>();
        overview.put("organizationId", orgId);
        overview.put("organizationName", admin.getOrganization().getName());
        overview.put("teacherCount", teachers.size());
        overview.put("studentCount", students.size());
        overview.put("pendingTeacherCount", pendingTeachers.size());
        overview.put("assessmentCount", assessments.size());
        overview.put("publishedCount", published);
        overview.put("attemptCount", allAttempts.size());
        overview.put("submittedCount", submitted);
        overview.put("teachers", mapUsers(teachers));
        overview.put("students", mapUsers(students));
        overview.put("pendingTeachers", mapUsers(pendingTeachers));
        overview.put("assessments", mapAssessments(assessments));
        overview.put("recentAttempts", mapAttempts(allAttempts));

        return overview;
    }

    @Transactional
    public Map<String, Object> approveTeacher(Long teacherId) {
        return updateTeacherApproval(teacherId, User.ApprovalStatus.APPROVED, true);
    }

    @Transactional
    public Map<String, Object> rejectTeacher(Long teacherId) {
        return updateTeacherApproval(teacherId, User.ApprovalStatus.REJECTED, false);
    }

    private Map<String, Object> updateTeacherApproval(
            Long teacherId,
            User.ApprovalStatus status,
            boolean active) {

        User admin = requireAdmin();

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Teacher not found"));

        if (!teacher.getOrganization().getId()
                .equals(admin.getOrganization().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Teacher not found");
        }

        if (teacher.getRole() != User.Role.TEACHER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "User is not a teacher");
        }

        teacher.setApprovalStatus(status);
        teacher.setActive(active);
        userRepository.save(teacher);

        Map<String, Object> response = new HashMap<>();
        response.put("message",
                status == User.ApprovalStatus.APPROVED
                        ? "Teacher approved successfully"
                        : "Teacher request rejected");
        response.put("teacherId", teacher.getId());
        response.put("approvalStatus", teacher.getApprovalStatus().name());
        response.put("active", teacher.getActive());
        return response;
    }

    private List<Map<String, Object>> mapUsers(List<User> users) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (User user : users) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", user.getId());
            row.put("fullName", user.getFullName());
            row.put("email", user.getEmail());
            row.put("role", user.getRole().name());
            row.put("active", user.getActive());
            row.put(
                    "approvalStatus",
                    user.getApprovalStatus() == null
                            ? User.ApprovalStatus.APPROVED.name()
                            : user.getApprovalStatus().name()
            );
            row.put("createdAt", user.getCreatedAt());
            rows.add(row);
        }
        return rows;
    }

    private List<Map<String, Object>> mapAssessments(List<Assessment> assessments) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Assessment assessment : assessments) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", assessment.getId());
            row.put("title", assessment.getTitle());
            row.put("status", assessment.getStatus().name());
            row.put("durationMinutes", assessment.getDurationMinutes());
            row.put("totalMarks", assessment.getTotalMarks());
            row.put("createdBy", assessment.getCreatedBy().getFullName());
            row.put("createdById", assessment.getCreatedBy().getId());
            rows.add(row);
        }
        return rows;
    }

    private List<Map<String, Object>> mapAttempts(List<ExamAttempt> attempts) {
        List<Map<String, Object>> rows = new ArrayList<>();

        attempts.stream()
                .sorted((a, b) -> {
                    if (a.getSubmittedAt() == null && b.getSubmittedAt() == null) {
                        return b.getStartedAt().compareTo(a.getStartedAt());
                    }
                    if (a.getSubmittedAt() == null) return 1;
                    if (b.getSubmittedAt() == null) return -1;
                    return b.getSubmittedAt().compareTo(a.getSubmittedAt());
                })
                .limit(20)
                .forEach(attempt -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("attemptId", attempt.getId());
                    row.put("assessmentId", attempt.getAssessment().getId());
                    row.put("assessmentTitle", attempt.getAssessment().getTitle());
                    row.put("studentId", attempt.getStudent().getId());
                    row.put("studentName", attempt.getStudent().getFullName());
                    row.put("status", attempt.getStatus().name());
                    row.put("score", attempt.getScore());
                    row.put("totalMarks", attempt.getAssessment().getTotalMarks());
                    row.put("startedAt", attempt.getStartedAt());
                    row.put("submittedAt", attempt.getSubmittedAt());
                    rows.add(row);
                });

        return rows;
    }
}
