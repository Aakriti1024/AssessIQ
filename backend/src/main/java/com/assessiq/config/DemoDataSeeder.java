package com.assessiq.config;

import com.assessiq.entity.*;
import com.assessiq.repository.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDataSeeder implements ApplicationRunner {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(
            OrganizationRepository organizationRepository,
            UserRepository userRepository,
            QuestionRepository questionRepository,
            AssessmentRepository assessmentRepository,
            AssessmentQuestionRepository assessmentQuestionRepository,
            PasswordEncoder passwordEncoder) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.assessmentRepository = assessmentRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (organizationRepository.count() > 0) {
            Organization org = organizationRepository.findBySlug("demo-academy")
                    .orElseGet(() -> organizationRepository.findAll().get(0));

            ensureAdminUser(org);
            return;
        }

        Organization org = organizationRepository.save(
                new Organization("Demo Academy", "demo-academy")
        );

        ensureAdminUser(org);

        User teacher = new User();
        teacher.setOrganization(org);
        teacher.setFullName("Demo Teacher");
        teacher.setEmail("teacher@demo.com");
        teacher.setPasswordHash(passwordEncoder.encode("Password123!"));
        teacher.setRole(User.Role.TEACHER);
        teacher.setApprovalStatus(User.ApprovalStatus.APPROVED);
        teacher.setActive(true);
        teacher = userRepository.save(teacher);

        User student = new User();
        student.setOrganization(org);
        student.setFullName("Demo Student");
        student.setEmail("student@demo.com");
        student.setPasswordHash(passwordEncoder.encode("Password123!"));
        student.setRole(User.Role.STUDENT);
        student.setApprovalStatus(User.ApprovalStatus.APPROVED);
        student.setActive(true);
        userRepository.save(student);

        Question q1 = createQuestion(
                org, teacher,
                "What is the capital of France?",
                Question.Difficulty.EASY, 1,
                new String[]{"Paris", "Lyon", "Marseille", "Nice"}, 0
        );
        Question q2 = createQuestion(
                org, teacher,
                "Which data structure uses FIFO order?",
                Question.Difficulty.EASY, 1,
                new String[]{"Stack", "Queue", "Tree", "Graph"}, 1
        );
        Question q3 = createQuestion(
                org, teacher,
                "What does HTTP stand for?",
                Question.Difficulty.MEDIUM, 2,
                new String[]{
                        "HyperText Transfer Protocol",
                        "High Transfer Text Process",
                        "Hyperlink Transfer Path",
                        "Host Transfer Protocol"
                }, 0
        );
        Question q4 = createQuestion(
                org, teacher,
                "Which keyword creates a subclass in Java?",
                Question.Difficulty.MEDIUM, 2,
                new String[]{"implements", "extends", "inherits", "super"}, 1
        );
        Question q5 = createQuestion(
                org, teacher,
                "What is the time complexity of binary search?",
                Question.Difficulty.HARD, 3,
                new String[]{"O(n)", "O(n log n)", "O(log n)", "O(1)"}, 2
        );
        Question q6 = createQuestion(
                org, teacher,
                "Which SQL statement removes a table permanently?",
                Question.Difficulty.HARD, 3,
                new String[]{"DELETE", "TRUNCATE", "DROP", "REMOVE"}, 2
        );

        Assessment assessment = new Assessment();
        assessment.setOrganization(org);
        assessment.setCreatedBy(teacher);
        assessment.setTitle("Demo Adaptive Quiz");
        assessment.setDescription(
                "Sample adaptive quiz with easy, medium, and hard questions."
        );
        assessment.setDurationMinutes(30);
        assessment.setTotalMarks(0);
        assessment.setStatus(Assessment.Status.DRAFT);
        assessment = assessmentRepository.save(assessment);

        attach(assessment, q1, 1);
        attach(assessment, q2, 2);
        attach(assessment, q3, 3);
        attach(assessment, q4, 4);
        attach(assessment, q5, 5);
        attach(assessment, q6, 6);

        int totalMarks = q1.getMarks() + q2.getMarks() + q3.getMarks()
                + q4.getMarks() + q5.getMarks() + q6.getMarks();
        assessment.setTotalMarks(totalMarks);
        assessment.setStatus(Assessment.Status.PUBLISHED);
        assessmentRepository.save(assessment);
    }

    private Question createQuestion(
            Organization org,
            User teacher,
            String text,
            Question.Difficulty difficulty,
            int marks,
            String[] optionTexts,
            int correctIndex) {

        Question question = new Question();
        question.setOrganization(org);
        question.setCreatedBy(teacher);
        question.setQuestionText(text);
        question.setDifficulty(difficulty);
        question.setMarks(marks);

        for (int i = 0; i < optionTexts.length; i++) {
            QuestionOption option = new QuestionOption();
            option.setOptionText(optionTexts[i]);
            option.setCorrect(i == correctIndex);
            question.addOption(option);
        }

        return questionRepository.save(question);
    }

    private void attach(Assessment assessment, Question question, int order) {
        AssessmentQuestion mapping = new AssessmentQuestion();
        mapping.setAssessment(assessment);
        mapping.setQuestion(question);
        mapping.setQuestionOrder(order);
        assessmentQuestionRepository.save(mapping);
    }

    private void ensureAdminUser(Organization org) {
        if (userRepository.existsByOrganizationIdAndEmail(
                org.getId(), "admin@demo.com")) {
            return;
        }

        User admin = new User();
        admin.setOrganization(org);
        admin.setFullName("Demo Admin");
        admin.setEmail("admin@demo.com");
        admin.setPasswordHash(passwordEncoder.encode("Password123!"));
        admin.setRole(User.Role.ADMIN);
        admin.setApprovalStatus(User.ApprovalStatus.APPROVED);
        admin.setActive(true);
        userRepository.save(admin);
    }
}
