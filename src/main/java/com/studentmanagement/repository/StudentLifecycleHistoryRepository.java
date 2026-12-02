package com.studentmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.StudentLifecycleHistory;

public interface StudentLifecycleHistoryRepository
        extends JpaRepository<StudentLifecycleHistory, Long> {

    @EntityGraph(attributePaths = {"actor", "approver", "admission"})
    List<StudentLifecycleHistory> findByStudent_IdOrderByRecordedAtUtcDescIdDesc(
            Integer studentId);
}
