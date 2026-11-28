
package com.assessiq.repository;

import com.assessiq.entity.AdaptiveQuestionDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdaptiveQuestionDeliveryRepository
        extends JpaRepository<AdaptiveQuestionDelivery, Long> {

    List<AdaptiveQuestionDelivery>
        findByAttemptIdOrderByDeliveryOrderAsc(Long attemptId);

    Optional<AdaptiveQuestionDelivery>
        findFirstByAttemptIdAndAnsweredAtIsNullOrderByDeliveryOrderAsc(
            Long attemptId
        );

    Optional<AdaptiveQuestionDelivery>
        findByAttemptIdAndQuestionId(
            Long attemptId,
            Long questionId
        );

    long countByAttemptId(Long attemptId);
}
