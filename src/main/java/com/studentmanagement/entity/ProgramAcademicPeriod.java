package com.studentmanagement.entity;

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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "program_academic_periods", uniqueConstraints = {
        @UniqueConstraint(name = "uk_program_academic_period",
                columnNames = {"program_id", "academic_period_id"})
})
public class ProgramAcademicPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_program_academic_period_program"))
    private Program program;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "academic_period_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_program_academic_period_period"))
    private AcademicPeriod academicPeriod;

    @Column(nullable = false)
    private boolean active = true;

    protected ProgramAcademicPeriod() {
    }

    public ProgramAcademicPeriod(Program program, AcademicPeriod academicPeriod) {
        this.program = program;
        this.academicPeriod = academicPeriod;
    }

    public Integer getId() {
        return id;
    }

    public Program getProgram() {
        return program;
    }

    public AcademicPeriod getAcademicPeriod() {
        return academicPeriod;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
