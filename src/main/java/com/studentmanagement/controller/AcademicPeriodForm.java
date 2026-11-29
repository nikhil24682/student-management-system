package com.studentmanagement.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AcademicPeriodForm {

    @NotBlank(message = "Academic period name is required")
    @Size(max = 255, message = "Academic period name must be 255 characters or fewer")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
