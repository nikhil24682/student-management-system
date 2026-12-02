package com.studentmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.CourseTransfer;

public interface CourseTransferRepository extends JpaRepository<CourseTransfer, Long> {

    boolean existsByAdmission_IdAndToProgram_Id(Integer admissionId, Integer programId);

    List<CourseTransfer> findByAdmission_IdOrderByRecordedAtUtcDesc(Integer admissionId);
}
