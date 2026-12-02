package com.studentmanagement.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CustomStudentStatusForm {

    @NotBlank(message = "Status name is required")
    @Size(max = 100, message = "Status name must be 100 characters or fewer")
    private String name;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description must be 255 characters or fewer")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
