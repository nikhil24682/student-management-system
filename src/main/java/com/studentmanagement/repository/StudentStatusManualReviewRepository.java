package com.studentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.StudentStatusManualReview;

public interface StudentStatusManualReviewRepository
        extends JpaRepository<StudentStatusManualReview, Long> {
}
