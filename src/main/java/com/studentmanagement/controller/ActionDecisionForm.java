package com.studentmanagement.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ActionDecisionForm {

    @Size(max = 4000, message = "Reason must be 4000 characters or fewer")
    private String reason;

    @NotBlank(message = "Effective time is required")
    private String effectiveAt;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getEffectiveAt() {
        return effectiveAt;
    }

    public void setEffectiveAt(String effectiveAt) {
        this.effectiveAt = effectiveAt;
    }
}
