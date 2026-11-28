package com.assessiq.service;

import com.assessiq.dto.RegisterRequest;
import com.assessiq.dto.LoginRequest;
import com.assessiq.entity.Organization;
import com.assessiq.entity.User;
import com.assessiq.repository.OrganizationRepository;
import com.assessiq.repository.UserRepository;
import com.assessiq.security.JwtService;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest request) {

        Organization organization = organizationRepository
                .findById(request.organizationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid organization"
                ));

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByOrganizationIdAndEmail(
                organization.getId(), email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        User.Role role;
        try {
            role = User.Role.valueOf(
                    request.role().trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must be TEACHER or STUDENT"
            );
        }

        if (role != User.Role.TEACHER && role != User.Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only TEACHER or STUDENT can self-register"
            );
        }

        User user = new User();
        user.setOrganization(organization);
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);

        if (role == User.Role.TEACHER) {
            user.setApprovalStatus(User.ApprovalStatus.PENDING);
            user.setActive(false);
        } else {
            user.setApprovalStatus(User.ApprovalStatus.APPROVED);
            user.setActive(true);
        }

        User savedUser = userRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", savedUser.getId());
        response.put("role", savedUser.getRole().name());
        response.put("approvalStatus", savedUser.getApprovalStatus().name());

        if (role == User.Role.TEACHER) {
            response.put(
                    "message",
                    "Teacher request submitted. Wait for admin approval before login."
            );
            response.put("requiresApproval", true);
        } else {
            response.put("message", "Student registered successfully");
            response.put("requiresApproval", false);
        }

        return response;
    }

    public Map<String, Object> login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByOrganizationIdAndEmail(
                        request.organizationId(),
                        email
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid credentials"
                ));

        if (user.getRole() == User.Role.TEACHER
                && user.getApprovalStatus() == User.ApprovalStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your teacher account is waiting for admin approval"
            );
        }

        if (user.getRole() == User.Role.TEACHER
                && user.getApprovalStatus() == User.ApprovalStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your teacher request was rejected by the admin"
            );
        }

        if (!Boolean.TRUE.equals(user.getActive())
                || user.getApprovalStatus() != User.ApprovalStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        String token = jwtService.generateToken(user);

        return Map.of(
                "message", "Login successful",
                "token", token,
                "tokenType", "Bearer",
                "userId", user.getId(),
                "fullName", user.getFullName(),
                "role", user.getRole().name(),
                "organizationId", request.organizationId()
        );
    }
}
