package com.studentmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

    @EntityGraph(attributePaths = {"program", "academicPeriod"})
    List<Enrollment> findByStudent_IdOrderByEnrolledOnDesc(Integer studentId);

    boolean existsByStudent_IdAndAcademicPeriod_Id(Integer studentId, Integer academicPeriodId);

    boolean existsByStudent_Id(Integer studentId);
}
