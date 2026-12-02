package com.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.studentmanagement.entity.EnrollmentStatusTransitionRule;
import com.studentmanagement.entity.EnrollmentStatusTransitionRuleId;

public interface EnrollmentStatusTransitionRuleRepository
        extends JpaRepository<EnrollmentStatusTransitionRule, EnrollmentStatusTransitionRuleId> {

    @Query("select rule from EnrollmentStatusTransitionRule rule "
            + "where rule.id.fromStatusCode = :fromStatus and rule.id.toStatusCode = :toStatus")
    Optional<EnrollmentStatusTransitionRule> findRule(
            @Param("fromStatus") String fromStatus,
            @Param("toStatus") String toStatus);

    List<EnrollmentStatusTransitionRule> findByActiveTrue();
}
