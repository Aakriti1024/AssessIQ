package com.assessiq.repository;

import com.assessiq.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssessmentRepository
        extends JpaRepository<Assessment, Long> {

    // Find all assessments belonging to an organization
    List<Assessment> findByOrganizationId(Long organizationId);

    // Find assessments created by a particular teacher
    List<Assessment> findByOrganizationIdAndCreatedById(
            Long organizationId,
            Long createdById
    );

    // Find assessments by status within an organization
    List<Assessment> findByOrganizationIdAndStatus(
            Long organizationId,
            Assessment.Status status
    );

    // Find a specific assessment within an organization
    Optional<Assessment> findByIdAndOrganizationId(
            Long id,
            Long organizationId
    );
}