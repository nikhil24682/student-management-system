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
@Table(name = "admissions")
public class Admission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_admissions_student"))
    private Student student;

    @Column(name = "admission_number", nullable = false, length = 32, unique = true)
    private String admissionNumber;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "branch_code", nullable = false, length = 8)
    private String branchCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_admissions_program"))
    private Program program;

    @Column(name = "created_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAtUtc;

    protected Admission() {
    }

    public Admission(Student student, String admissionNumber, LocalDate admissionDate,
                     String branchCode, Program program) {
        this.student = student;
        this.admissionNumber = admissionNumber;
        this.admissionDate = admissionDate;
        this.branchCode = branchCode;
        this.program = program;
    }

    public Integer getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public Program getProgram() {
        return program;
    }

    public void setProgram(Program program) {
        this.program = program;
    }

    public LocalDateTime getCreatedAtUtc() {
        return createdAtUtc;
    }
}
