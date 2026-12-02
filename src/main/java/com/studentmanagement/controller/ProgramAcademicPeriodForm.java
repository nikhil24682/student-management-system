package com.studentmanagement.controller;

import jakarta.validation.constraints.NotNull;

public class ProgramAcademicPeriodForm {

    @NotNull(message = "Select a program")
    private Integer programId;

    @NotNull(message = "Select an academic period")
    private Integer academicPeriodId;

    public Integer getProgramId() {
        return programId;
    }

    public void setProgramId(Integer programId) {
        this.programId = programId;
    }

    public Integer getAcademicPeriodId() {
        return academicPeriodId;
    }

    public void setAcademicPeriodId(Integer academicPeriodId) {
        this.academicPeriodId = academicPeriodId;
    }
}
