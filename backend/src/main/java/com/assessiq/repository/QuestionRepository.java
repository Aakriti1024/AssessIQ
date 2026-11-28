package com.assessiq.repository;

import com.assessiq.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository
        extends JpaRepository<Question, Long> {

    // Get questions belonging to an organization
    List<Question> findByOrganizationId(Long organizationId);

    // Get questions created by a specific teacher
    List<Question> findByOrganizationIdAndCreatedById(
            Long organizationId,
            Long createdById
    );

    // Filter questions by difficulty
    List<Question> findByOrganizationIdAndDifficulty(
            Long organizationId,
            Question.Difficulty difficulty
    );

    // Find a question within the correct organization
    Optional<Question> findByIdAndOrganizationId(
            Long id,
            Long organizationId
    );
}