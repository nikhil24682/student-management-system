package com.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.studentmanagement.entity.StudentStatusTransitionRule;
import com.studentmanagement.entity.StudentStatusTransitionRuleId;

public interface StudentStatusTransitionRuleRepository
        extends JpaRepository<StudentStatusTransitionRule, StudentStatusTransitionRuleId> {

    @EntityGraph(attributePaths = {"fromStatus", "toStatus"})
    @Query("select rule from StudentStatusTransitionRule rule where rule.active = true "
            + "order by rule.fromStatus.name, rule.toStatus.name")
    List<StudentStatusTransitionRule> findActiveRules();

    @Query("select rule from StudentStatusTransitionRule rule "
            + "join fetch rule.fromStatus join fetch rule.toStatus "
            + "order by rule.fromStatus.name, rule.toStatus.name")
    List<StudentStatusTransitionRule> findAllWithStatuses();

    @EntityGraph(attributePaths = {"fromStatus", "toStatus"})
    @Query("select rule from StudentStatusTransitionRule rule "
            + "join fetch rule.fromStatus join fetch rule.toStatus "
            + "where rule.id.fromStatusCode = :fromStatus")
    List<StudentStatusTransitionRule> findFromStatus(
            @Param("fromStatus") String fromStatusCode);

    @EntityGraph(attributePaths = {"fromStatus", "toStatus"})
    @Query("select rule from StudentStatusTransitionRule rule "
            + "where rule.id.fromStatusCode = :fromStatus "
            + "and rule.id.toStatusCode = :toStatus")
    Optional<StudentStatusTransitionRule> findRule(
            @Param("fromStatus") String fromStatusCode,
            @Param("toStatus") String toStatusCode);
}
