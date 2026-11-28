
package com.assessiq.repository;

import com.assessiq.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentAnswerRepository
        extends JpaRepository<StudentAnswer, Long> {

    // Retrieve all answers belonging to an exam attempt
    List<StudentAnswer> findByAttemptId(Long attemptId);

    // Find an existing answer for a particular question
    Optional<StudentAnswer> findByAttemptIdAndQuestionId(
            Long attemptId,
            Long questionId
    );

    // Count answered questions in an attempt
    long countByAttemptId(Long attemptId);
}
