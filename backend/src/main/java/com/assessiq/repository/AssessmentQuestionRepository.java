
package com.assessiq.repository;

import com.assessiq.entity.AssessmentQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssessmentQuestionRepository
        extends JpaRepository<AssessmentQuestion, Long> {

    // Get all questions for an assessment in exam order
    List<AssessmentQuestion>
        findByAssessmentIdOrderByQuestionOrderAsc(
            Long assessmentId
        );

    // Check whether a question is already attached
    boolean existsByAssessmentIdAndQuestionId(
            Long assessmentId,
            Long questionId
    );

    // Find a specific question attached to an assessment
    Optional<AssessmentQuestion>
        findByAssessmentIdAndQuestionId(
            Long assessmentId,
            Long questionId
        );

    // Find the mapping for a specific position
    Optional<AssessmentQuestion>
        findByAssessmentIdAndQuestionOrder(
            Long assessmentId,
            Integer questionOrder
        );

    // Count questions attached to an assessment
    long countByAssessmentId(Long assessmentId);
}
