package com.studentmanagement.service;

import java.time.LocalDate;

public class EnrollmentView {

    private final Integer id;
    private final String admissionNumber;
    private final String programCode;
    private final String programName;
    private final String academicPeriodName;
    private final LocalDate enrolledOn;
    private final String status;

    public EnrollmentView(Integer id, String admissionNumber, String programCode,
                          String programName, String academicPeriodName,
                          LocalDate enrolledOn, String status) {
        this.id = id;
        this.admissionNumber = admissionNumber;
        this.programCode = programCode;
        this.programName = programName;
        this.academicPeriodName = academicPeriodName;
        this.enrolledOn = enrolledOn;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public String getProgramCode() {
        return programCode;
    }

    public String getAdmissionNumber() {
        return admissionNumber;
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

    public String getStatus() {
        return status;
    }
}
