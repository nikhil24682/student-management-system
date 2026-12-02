package com.studentmanagement.entity;

import java.time.LocalDate;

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
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollments_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollments_program"))
    private Program program;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "academic_period_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_enrollments_period"))
    private AcademicPeriod academicPeriod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "fk_enrollments_admission"))
    private Admission admission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_transfer_id",
            foreignKey = @ForeignKey(name = "fk_enrollments_course_transfer"))
    private CourseTransfer courseTransfer;

    @Column(length = 24)
    private String status;

    @Column(name = "legacy_status", length = 255)
    private String legacyStatus;

    @Column(name = "enrolled_on", nullable = false)
    private LocalDate enrolledOn;

    protected Enrollment() {
    }

    public Enrollment(Student student, Program program, AcademicPeriod academicPeriod,
                      LocalDate enrolledOn) {
        this.student = student;
        this.program = program;
        this.academicPeriod = academicPeriod;
        this.enrolledOn = enrolledOn;
        this.status = "ACTIVE";
    }

    public Enrollment(Student student, Program program, AcademicPeriod academicPeriod,
                      Admission admission, LocalDate enrolledOn) {
        this(student, program, academicPeriod, enrolledOn);
        this.admission = admission;
    }

    public Enrollment(Student student, Program program, AcademicPeriod academicPeriod,
                      Admission admission, CourseTransfer courseTransfer, LocalDate enrolledOn) {
        this(student, program, academicPeriod, admission, enrolledOn);
        this.courseTransfer = courseTransfer;
    }

    public Integer getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Program getProgram() {
        return program;
    }

    public AcademicPeriod getAcademicPeriod() {
        return academicPeriod;
    }

    public Admission getAdmission() {
        return admission;
    }

    public CourseTransfer getCourseTransfer() {
        return courseTransfer;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLegacyStatus() {
        return legacyStatus;
    }

    public LocalDate getEnrolledOn() {
        return enrolledOn;
    }
}
