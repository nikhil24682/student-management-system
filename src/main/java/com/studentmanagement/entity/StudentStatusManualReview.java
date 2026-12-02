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
@Table(name = "student_status_manual_reviews")
public class StudentStatusManualReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_student_status_review_student"))
    private Student student;

    @Column(name = "legacy_status_snapshot", length = 255)
    private String legacyStatusSnapshot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewed_status_code", nullable = false,
            foreignKey = @ForeignKey(name = "fk_student_status_review_status"))
    private StudentStatusDefinition reviewedStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewed_by_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_student_status_review_actor"))
    private User reviewedBy;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "reviewed_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime reviewedAtUtc;

    protected StudentStatusManualReview() {
    }

    public StudentStatusManualReview(Student student, StudentStatusDefinition reviewedStatus,
                                     User reviewedBy, String reason) {
        this.student = student;
        this.legacyStatusSnapshot = student.getLegacyStatus();
        this.reviewedStatus = reviewedStatus;
        this.reviewedBy = reviewedBy;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public String getLegacyStatusSnapshot() {
        return legacyStatusSnapshot;
    }

    public StudentStatusDefinition getReviewedStatus() {
        return reviewedStatus;
    }

    public User getReviewedBy() {
        return reviewedBy;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getReviewedAtUtc() {
        return reviewedAtUtc;
    }
}
