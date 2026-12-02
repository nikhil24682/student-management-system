package com.studentmanagement.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.studentmanagement.entity.LifecycleTransitionAction;

public interface LifecycleTransitionActionRepository
        extends JpaRepository<LifecycleTransitionAction, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select action from LifecycleTransitionAction action where action.id = :id")
    Optional<LifecycleTransitionAction> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"student", "enrollment", "admission", "requestedBy"})
    @Query("select action from LifecycleTransitionAction action "
            + "where action.state = 'SCHEDULED' and action.effectiveAtUtc <= :now "
            + "order by action.effectiveAtUtc, action.id")
    List<LifecycleTransitionAction> findDueActionsForUpdate(
            @Param("now") LocalDateTime now);

    @EntityGraph(attributePaths = {
            "student", "enrollment", "enrollment.program", "enrollment.academicPeriod",
            "requestedBy", "approvedBy"})
    List<LifecycleTransitionAction> findByStateOrderByRequestedAtUtcAsc(String state);

    boolean existsByStudent_IdAndSubjectTypeAndStateIn(
            Integer studentId, String subjectType, List<String> states);

    boolean existsByEnrollment_IdAndStateIn(Integer enrollmentId, List<String> states);
}
