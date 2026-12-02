package com.studentmanagement.controller;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LifecycleTransitionForm {

    @NotBlank(message = "Select a destination status")
    private String targetStatusCode;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime effectiveAt;

    @Size(max = 4000, message = "Reason must be 4000 characters or fewer")
    private String reason;

    public String getTargetStatusCode() {
        return targetStatusCode;
    }

    public void setTargetStatusCode(String targetStatusCode) {
        this.targetStatusCode = targetStatusCode;
    }

    public LocalDateTime getEffectiveAt() {
        return effectiveAt;
    }

    public void setEffectiveAt(LocalDateTime effectiveAt) {
        this.effectiveAt = effectiveAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
