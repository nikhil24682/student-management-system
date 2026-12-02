package com.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.ProgramAcademicPeriod;

public interface ProgramAcademicPeriodRepository
        extends JpaRepository<ProgramAcademicPeriod, Integer> {

    @EntityGraph(attributePaths = {"program", "academicPeriod"})
    List<ProgramAcademicPeriod> findByProgram_IdOrderByAcademicPeriod_NameDesc(Integer programId);

    @EntityGraph(attributePaths = {"program", "academicPeriod"})
    List<ProgramAcademicPeriod> findAllByOrderByProgram_NameAscAcademicPeriod_NameDesc();

    @EntityGraph(attributePaths = {"academicPeriod"})
    List<ProgramAcademicPeriod>
            findByProgram_IdAndActiveTrueAndProgram_ActiveTrueAndAcademicPeriod_ActiveTrueOrderByAcademicPeriod_NameDesc(
                    Integer programId);

    Optional<ProgramAcademicPeriod> findByProgram_IdAndAcademicPeriod_Id(
            Integer programId, Integer academicPeriodId);
}
