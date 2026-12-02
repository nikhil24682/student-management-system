package com.studentmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.EnrollmentLifecycleHistory;

public interface EnrollmentLifecycleHistoryRepository
        extends JpaRepository<EnrollmentLifecycleHistory, Long> {

    @EntityGraph(attributePaths = {"actor", "approver", "admission"})
    List<EnrollmentLifecycleHistory> findByStudent_IdOrderByRecordedAtUtcDescIdDesc(
            Integer studentId);
}
