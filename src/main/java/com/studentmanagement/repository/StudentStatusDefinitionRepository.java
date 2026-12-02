package com.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.StudentStatusDefinition;

public interface StudentStatusDefinitionRepository
        extends JpaRepository<StudentStatusDefinition, String> {

    List<StudentStatusDefinition> findByActiveTrueOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    Optional<StudentStatusDefinition> findByNameIgnoreCase(String name);
}
