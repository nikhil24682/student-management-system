package com.studentmanagement.controller;

import jakarta.validation.constraints.NotNull;

public class EnrollmentForm {

    @NotNull(message = "Select an academic period")
    private Integer academicPeriodId;

    public Integer getAcademicPeriodId() {
        return academicPeriodId;
    }

    public void setAcademicPeriodId(Integer academicPeriodId) {
        this.academicPeriodId = academicPeriodId;
    }
}
