package com.studentmanagement.entity;

import java.time.LocalDateTime;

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
@Table(name = "lifecycle_transition_actions")
public class LifecycleTransitionAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subject_type", nullable = false, length = 20)
    private String subjectType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_lifecycle_action_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id",
            foreignKey = @ForeignKey(name = "fk_lifecycle_action_enrollment"))
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id",
            foreignKey = @ForeignKey(name = "fk_lifecycle_action_admission"))
    private Admission admission;

    @Column(name = "previous_status_code", nullable = false, length = 50)
    private String previousStatusCode;

    @Column(name = "target_status_code", nullable = false, length = 50)
    private String targetStatusCode;

    @Column(name = "effective_at_utc", nullable = false)
    private LocalDateTime effectiveAtUtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_lifecycle_action_requester"))
    private User requestedBy;

    @Column(name = "requested_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime requestedAtUtc;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "action_type", nullable = false, length = 30)
    private String actionType;

    @Column(nullable = false, length = 30)
    private String state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_user_id",
            foreignKey = @ForeignKey(name = "fk_lifecycle_action_approver"))
    private User approvedBy;

    @Column(name = "approved_at_utc")
    private LocalDateTime approvedAtUtc;

    @Column(name = "decision_reason", columnDefinition = "TEXT")
    private String decisionReason;

    @Column(name = "executed_at_utc")
    private LocalDateTime executedAtUtc;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    protected LifecycleTransitionAction() {
    }

    public LifecycleTransitionAction(String subjectType, Student student, Enrollment enrollment,
                                     Admission admission, String previousStatusCode,
                                     String targetStatusCode, LocalDateTime effectiveAtUtc,
                                     User requestedBy, String reason, String actionType,
                                     String state) {
        this.subjectType = subjectType;
        this.student = student;
        this.enrollment = enrollment;
        this.admission = admission;
        this.previousStatusCode = previousStatusCode;
        this.targetStatusCode = targetStatusCode;
        this.effectiveAtUtc = effectiveAtUtc;
        this.requestedBy = requestedBy;
        this.reason = reason;
        this.actionType = actionType;
        this.state = state;
    }

    public Long getId() {
        return id;
    }

    public String getSubjectType() {
        return subjectType;
    }

    public Student getStudent() {
        return student;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public Admission getAdmission() {
        return admission;
    }

    public String getPreviousStatusCode() {
        return previousStatusCode;
    }

    public String getTargetStatusCode() {
        return targetStatusCode;
    }

    public LocalDateTime getEffectiveAtUtc() {
        return effectiveAtUtc;
    }

    public User getRequestedBy() {
        return requestedBy;
    }

    public LocalDateTime getRequestedAtUtc() {
        return requestedAtUtc;
    }

    public String getReason() {
        return reason;
    }

    public String getActionType() {
        return actionType;
    }

    public String getState() {
        return state;
    }

    public User getApprovedBy() {
        return approvedBy;
    }

    public LocalDateTime getApprovedAtUtc() {
        return approvedAtUtc;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public LocalDateTime getExecutedAtUtc() {
        return executedAtUtc;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void approve(User approver, LocalDateTime decidedAt, String decisionReason,
                        String resultingState) {
        this.approvedBy = approver;
        this.approvedAtUtc = decidedAt;
        this.decisionReason = decisionReason;
        this.actionType = "APPROVED_REQUEST";
        this.state = resultingState;
    }

    public void reject(User approver, LocalDateTime decidedAt, String decisionReason) {
        this.approve(approver, decidedAt, decisionReason, "REJECTED");
    }

    public void reschedule(LocalDateTime effectiveAtUtc, String reason) {
        this.effectiveAtUtc = effectiveAtUtc;
        this.reason = reason;
    }

    public void cancel() {
        this.state = "CANCELLED";
    }

    public void markExecuted(LocalDateTime executedAtUtc) {
        this.state = "EXECUTED";
        this.executedAtUtc = executedAtUtc;
    }

    public void markFailed(String failureReason) {
        this.state = "FAILED";
        this.failureReason = failureReason;
    }
}
