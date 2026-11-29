package com.studentmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.AcademicPeriod;

public interface AcademicPeriodRepository extends JpaRepository<AcademicPeriod, Integer> {

    boolean existsByName(String name);

    List<AcademicPeriod> findAllByOrderByNameDesc();

    List<AcademicPeriod> findByActiveTrueOrderByNameDesc();
}
