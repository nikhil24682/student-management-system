package com.studentmanagement.controller;

import jakarta.validation.constraints.NotBlank;

public class StudentStatusRuleForm {

    @NotBlank(message = "Select a current status")
    private String fromStatusCode;

    @NotBlank(message = "Select a destination status")
    private String toStatusCode;

    private boolean reasonRequired;

    public String getFromStatusCode() {
        return fromStatusCode;
    }

    public void setFromStatusCode(String fromStatusCode) {
        this.fromStatusCode = fromStatusCode;
    }

    public String getToStatusCode() {
        return toStatusCode;
    }

    public void setToStatusCode(String toStatusCode) {
        this.toStatusCode = toStatusCode;
    }

    public boolean isReasonRequired() {
        return reasonRequired;
    }

    public void setReasonRequired(boolean reasonRequired) {
        this.reasonRequired = reasonRequired;
    }
}
