package com.studentmanagement.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StatusReviewForm {

    @NotBlank(message = "Select a verified status")
    private String statusCode;

    @NotBlank(message = "A review reason is required")
    @Size(max = 4000, message = "Review reason must be 4000 characters or fewer")
    private String reason;

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
