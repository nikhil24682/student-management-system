package com.studentmanagement.controller;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CourseTransferForm {

    @NotNull(message = "Select a destination program")
    private Integer destinationProgramId;

    @NotEmpty(message = "Select at least one destination academic period")
    private List<@NotNull Integer> academicPeriodIds = new ArrayList<>();

    @NotBlank(message = "A transfer reason is required")
    @Size(max = 4000, message = "Transfer reason must be 4000 characters or fewer")
    private String reason;

    public Integer getDestinationProgramId() {
        return destinationProgramId;
    }

    public void setDestinationProgramId(Integer destinationProgramId) {
        this.destinationProgramId = destinationProgramId;
    }

    public List<Integer> getAcademicPeriodIds() {
        return academicPeriodIds;
    }

    public void setAcademicPeriodIds(List<Integer> academicPeriodIds) {
        this.academicPeriodIds = academicPeriodIds == null
                ? new ArrayList<>() : new ArrayList<>(academicPeriodIds);
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
