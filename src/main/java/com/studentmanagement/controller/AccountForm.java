package com.studentmanagement.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AccountForm {

    @NotBlank(message = "Username is required")
    @Size(max = 255, message = "Username must be 255 characters or fewer")
    private String username;

    @NotBlank(message = "Initial password is required")
    private String password;

    @NotBlank(message = "Select a role")
    @Pattern(regexp = "USER|REGISTRAR", message = "Select USER or REGISTRAR")
    private String role;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
