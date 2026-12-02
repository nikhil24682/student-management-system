package com.studentmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import com.studentmanagement.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

    @EntityGraph(attributePaths = {"program", "academicPeriod", "admission"})
    List<Enrollment> findByStudent_IdOrderByEnrolledOnDesc(Integer studentId);

    boolean existsByStudent_IdAndAcademicPeriod_IdAndStatusIn(
            Integer studentId, Integer academicPeriodId, List<String> statuses);

    boolean existsByStudent_Id(Integer studentId);

    boolean existsByStudent_IdAndProgram_Id(Integer studentId, Integer programId);

    @EntityGraph(attributePaths = {"program", "academicPeriod", "admission"})
    List<Enrollment> findByStudent_IdAndStatusIn(Integer studentId, List<String> statuses);

    @EntityGraph(attributePaths = {"student", "program", "academicPeriod", "admission"})
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select enrollment from Enrollment enrollment where enrollment.id = :id")
    java.util.Optional<Enrollment> findByIdForUpdate(@Param("id") Integer id);

    @EntityGraph(attributePaths = {"program", "academicPeriod", "admission"})
    List<Enrollment> findByAdmission_IdAndStatusInOrderByEnrolledOnAsc(
            Integer admissionId, List<String> statuses);
}
