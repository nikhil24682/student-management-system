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
@Table(name = "student_lifecycle_histories")
public class StudentLifecycleHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_student_history_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id",
            foreignKey = @ForeignKey(name = "fk_student_history_admission"))
    private Admission admission;

    @Column(name = "previous_status_code", length = 50)
    private String previousStatusCode;

    @Column(name = "previous_status_name", length = 100)
    private String previousStatusName;

    @Column(name = "new_status_code", nullable = false, length = 50)
    private String newStatusCode;

    @Column(name = "new_status_name", nullable = false, length = 100)
    private String newStatusName;

    @Column(name = "effective_at_utc", nullable = false)
    private LocalDateTime effectiveAtUtc;

    @Column(name = "recorded_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime recordedAtUtc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id", foreignKey = @ForeignKey(name = "fk_student_history_actor"))
    private User actor;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "action_type", nullable = false, length = 30)
    private String actionType;

    @Column(name = "transition_action_id")
    private Long transitionActionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_user_id",
            foreignKey = @ForeignKey(name = "fk_student_history_approver"))
    private User approver;

    @Column(name = "approved_at_utc")
    private LocalDateTime approvedAtUtc;

    @Column(name = "approval_reason", columnDefinition = "TEXT")
    private String approvalReason;

    @Column(name = "legacy_status_snapshot", length = 255)
    private String legacyStatusSnapshot;

    protected StudentLifecycleHistory() {
    }

    public StudentLifecycleHistory(Student student, Admission admission,
                                   String previousStatusCode, String previousStatusName,
                                   String newStatusCode, String newStatusName,
                                   LocalDateTime effectiveAtUtc, User actor, String reason,
                                   String actionType, Long transitionActionId, User approver,
                                   LocalDateTime approvedAtUtc, String approvalReason,
                                   String legacyStatusSnapshot) {
        this.student = student;
        this.admission = admission;
        this.previousStatusCode = previousStatusCode;
        this.previousStatusName = previousStatusName;
        this.newStatusCode = newStatusCode;
        this.newStatusName = newStatusName;
        this.effectiveAtUtc = effectiveAtUtc;
        this.actor = actor;
        this.reason = reason;
        this.actionType = actionType;
        this.transitionActionId = transitionActionId;
        this.approver = approver;
        this.approvedAtUtc = approvedAtUtc;
        this.approvalReason = approvalReason;
        this.legacyStatusSnapshot = legacyStatusSnapshot;
    }

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public String getPreviousStatusCode() {
        return previousStatusCode;
    }

    public String getPreviousStatusName() {
        return previousStatusName;
    }

    public String getNewStatusCode() {
        return newStatusCode;
    }

    public String getNewStatusName() {
        return newStatusName;
    }

    public LocalDateTime getEffectiveAtUtc() {
        return effectiveAtUtc;
    }

    public LocalDateTime getRecordedAtUtc() {
        return recordedAtUtc;
    }

    public User getActor() {
        return actor;
    }

    public String getReason() {
        return reason;
    }

    public String getActionType() {
        return actionType;
    }
}
