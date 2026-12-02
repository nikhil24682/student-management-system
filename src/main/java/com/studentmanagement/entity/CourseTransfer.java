package com.studentmanagement.entity;

import java.time.LocalDate;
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
@Table(name = "course_transfers")
public class CourseTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admission_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_course_transfer_admission"))
    private Admission admission;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_course_transfer_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_program_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_course_transfer_from_program"))
    private Program fromProgram;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_program_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_course_transfer_to_program"))
    private Program toProgram;

    @Column(name = "transfer_date", nullable = false)
    private LocalDate transferDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_course_transfer_actor"))
    private User actor;

    @Column(name = "recorded_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime recordedAtUtc;

    protected CourseTransfer() {
    }

    public CourseTransfer(Admission admission, Student student, Program fromProgram,
                          Program toProgram, LocalDate transferDate, String reason, User actor) {
        this.admission = admission;
        this.student = student;
        this.fromProgram = fromProgram;
        this.toProgram = toProgram;
        this.transferDate = transferDate;
        this.reason = reason;
        this.actor = actor;
    }

    public Long getId() {
        return id;
    }

    public Admission getAdmission() {
        return admission;
    }

    public Student getStudent() {
        return student;
    }

    public Program getFromProgram() {
        return fromProgram;
    }

    public Program getToProgram() {
        return toProgram;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public String getReason() {
        return reason;
    }

    public User getActor() {
        return actor;
    }

    public LocalDateTime getRecordedAtUtc() {
        return recordedAtUtc;
    }
}
