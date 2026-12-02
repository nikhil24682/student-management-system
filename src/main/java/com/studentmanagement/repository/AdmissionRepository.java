package com.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.studentmanagement.entity.Admission;

public interface AdmissionRepository extends JpaRepository<Admission, Integer> {

    @EntityGraph(attributePaths = {"program"})
    List<Admission> findByStudent_IdOrderByCreatedAtUtcDescIdDesc(Integer studentId);

    @EntityGraph(attributePaths = {"student", "program"})
    List<Admission> findByStudent_IdIn(List<Integer> studentIds);

    @EntityGraph(attributePaths = {"program"})
    Optional<Admission> findFirstByStudent_IdOrderByCreatedAtUtcDescIdDesc(Integer studentId);

    boolean existsByStudent_IdAndProgram_Id(Integer studentId, Integer programId);

    boolean existsByAdmissionNumber(String admissionNumber);

    @EntityGraph(attributePaths = {"student"})
    @Query("select admission from Admission admission where admission.id in "
            + "(select max(latest.id) from Admission latest "
            + "where latest.student.id in :studentIds group by latest.student.id)")
    List<Admission> findLatestAdmissionsByStudentIds(
            @Param("studentIds") List<Integer> studentIds);
}
