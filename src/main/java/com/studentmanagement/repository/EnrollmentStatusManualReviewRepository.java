package com.studentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.EnrollmentStatusManualReview;

public interface EnrollmentStatusManualReviewRepository
        extends JpaRepository<EnrollmentStatusManualReview, Long> {
}
