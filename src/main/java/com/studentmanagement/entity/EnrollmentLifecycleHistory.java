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
@Table(name = "enrollment_lifecycle_histories")
public class EnrollmentLifecycleHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollment_history_enrollment"))
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollment_history_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id",
            foreignKey = @ForeignKey(name = "fk_enrollment_history_admission"))
    private Admission admission;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollment_history_program"))
    private Program program;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "academic_period_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollment_history_period"))
    private AcademicPeriod academicPeriod;

    @Column(name = "program_code_snapshot", nullable = false, length = 50)
    private String programCodeSnapshot;

    @Column(name = "program_name_snapshot", nullable = false, length = 255)
    private String programNameSnapshot;

    @Column(name = "academic_period_snapshot", nullable = false, length = 255)
    private String academicPeriodSnapshot;

    @Column(name = "previous_status_code", length = 24)
    private String previousStatusCode;

    @Column(name = "previous_status_name", length = 100)
    private String previousStatusName;

    @Column(name = "new_status_code", nullable = false, length = 24)
    private String newStatusCode;

    @Column(name = "new_status_name", nullable = false, length = 100)
    private String newStatusName;

    @Column(name = "effective_at_utc", nullable = false)
    private LocalDateTime effectiveAtUtc;

    @Column(name = "recorded_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime recordedAtUtc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id",
            foreignKey = @ForeignKey(name = "fk_enrollment_history_actor"))
    private User actor;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "action_type", nullable = false, length = 30)
    private String actionType;

    @Column(name = "transition_action_id")
    private Long transitionActionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_user_id",
            foreignKey = @ForeignKey(name = "fk_enrollment_history_approver"))
    private User approver;

    @Column(name = "approved_at_utc")
    private LocalDateTime approvedAtUtc;

    @Column(name = "approval_reason", columnDefinition = "TEXT")
    private String approvalReason;

    protected EnrollmentLifecycleHistory() {
    }

    public EnrollmentLifecycleHistory(Enrollment enrollment, String previousStatusCode,
                                      String previousStatusName, String newStatusCode,
                                      String newStatusName, LocalDateTime effectiveAtUtc,
                                      User actor, String reason, String actionType,
                                      Long transitionActionId, User approver,
                                      LocalDateTime approvedAtUtc, String approvalReason) {
        this.enrollment = enrollment;
        this.student = enrollment.getStudent();
        this.admission = enrollment.getAdmission();
        this.program = enrollment.getProgram();
        this.academicPeriod = enrollment.getAcademicPeriod();
        this.programCodeSnapshot = enrollment.getProgram().getCode();
        this.programNameSnapshot = enrollment.getProgram().getName();
        this.academicPeriodSnapshot = enrollment.getAcademicPeriod().getName();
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
    }

    public Long getId() {
        return id;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public String getProgramCodeSnapshot() {
        return programCodeSnapshot;
    }

    public String getProgramNameSnapshot() {
        return programNameSnapshot;
    }

    public String getAcademicPeriodSnapshot() {
        return academicPeriodSnapshot;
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

    public User getApprover() {
        return approver;
    }

    public LocalDateTime getApprovedAtUtc() {
        return approvedAtUtc;
    }
}
