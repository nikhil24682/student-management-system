package com.studentmanagement.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProgramForm {

    @NotBlank(message = "Program code is required")
    @Size(max = 50, message = "Program code must be 50 characters or fewer")
    private String code;

    @NotBlank(message = "Program name is required")
    @Size(max = 255, message = "Program name must be 255 characters or fewer")
    private String name;

    @Pattern(regexp = "([A-Za-z0-9]{2,8})?",
            message = "Branch code must be 2 to 8 letters or numbers")
    private String branchCode;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }
}
