package com.studentmanagement.service;

import java.time.LocalDate;

public class EnrollmentView {

    private final Integer id;
    private final String programCode;
    private final String programName;
    private final String academicPeriodName;
    private final LocalDate enrolledOn;

    public EnrollmentView(Integer id, String programCode, String programName,
                          String academicPeriodName, LocalDate enrolledOn) {
        this.id = id;
        this.programCode = programCode;
        this.programName = programName;
        this.academicPeriodName = academicPeriodName;
        this.enrolledOn = enrolledOn;
    }

    public Integer getId() {
        return id;
    }

    public String getProgramCode() {
        return programCode;
    }

    public String getProgramName() {
        return programName;
    }

    public String getAcademicPeriodName() {
        return academicPeriodName;
    }

    public LocalDate getEnrolledOn() {
        return enrolledOn;
    }
}
