package com.assessiq.repository;

import com.assessiq.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByOrganizationIdAndEmail(
            Long organizationId,
            String email
    );

    boolean existsByOrganizationIdAndEmail(
            Long organizationId,
            String email
    );

    List<User> findByOrganizationIdAndRole(
            Long organizationId,
            User.Role role
    );

    List<User> findByOrganizationIdAndRoleAndApprovalStatus(
            Long organizationId,
            User.Role role,
            User.ApprovalStatus approvalStatus
    );
}