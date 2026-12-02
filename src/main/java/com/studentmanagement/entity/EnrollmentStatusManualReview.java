package com.studentmanagement.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Immutable
@Table(name = "enrollment_status_manual_reviews")
public class EnrollmentStatusManualReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollment_status_review_enrollment"))
    private Enrollment enrollment;

    @Column(name = "legacy_status_snapshot", length = 255)
    private String legacyStatusSnapshot;

    @Column(name = "reviewed_status_code", nullable = false, length = 24)
    private String reviewedStatusCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewed_by_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollment_status_review_actor"))
    private User reviewedBy;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "reviewed_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime reviewedAtUtc;

    protected EnrollmentStatusManualReview() {
    }

    public EnrollmentStatusManualReview(Enrollment enrollment, String reviewedStatusCode,
                                        User reviewedBy, String reason) {
        this.enrollment = enrollment;
        this.legacyStatusSnapshot = enrollment.getLegacyStatus();
        this.reviewedStatusCode = reviewedStatusCode;
        this.reviewedBy = reviewedBy;
        this.reason = reason;
    }
}
