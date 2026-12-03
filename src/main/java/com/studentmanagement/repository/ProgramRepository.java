package com.studentmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.Program;

public interface ProgramRepository extends JpaRepository<Program, Integer> {

    boolean existsByCode(String code);

    List<Program> findAllByOrderByNameAsc();

    List<Program> findByActiveTrueOrderByNameAsc();

    List<Program> findByActiveTrueAndBranchCodeIsNotNullOrderByNameAsc();
}
