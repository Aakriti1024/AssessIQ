package com.assessiq.repository;

import com.assessiq.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionOptionRepository
        extends JpaRepository<QuestionOption, Long> {

    // Get all options for a particular question
    List<QuestionOption> findByQuestionId(Long questionId);

}