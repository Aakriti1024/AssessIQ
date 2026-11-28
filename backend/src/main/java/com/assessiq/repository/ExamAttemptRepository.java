
package com.assessiq.repository;

import com.assessiq.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository
        extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByStudentId(Long studentId);

    List<ExamAttempt> findByAssessmentId(Long assessmentId);

    Optional<ExamAttempt>
        findFirstByAssessmentIdAndStudentIdAndStatus(
            Long assessmentId,
            Long studentId,
            ExamAttempt.Status status
        );
}
