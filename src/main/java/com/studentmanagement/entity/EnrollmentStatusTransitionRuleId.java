package com.studentmanagement.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EnrollmentStatusTransitionRuleId implements Serializable {

    @Column(name = "from_status_code", length = 24)
    private String fromStatusCode;

    @Column(name = "to_status_code", length = 24)
    private String toStatusCode;

    protected EnrollmentStatusTransitionRuleId() {
    }

    public EnrollmentStatusTransitionRuleId(String fromStatusCode, String toStatusCode) {
        this.fromStatusCode = fromStatusCode;
        this.toStatusCode = toStatusCode;
    }

    public String getFromStatusCode() {
        return fromStatusCode;
    }

    public String getToStatusCode() {
        return toStatusCode;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof EnrollmentStatusTransitionRuleId that)) {
            return false;
        }
        return Objects.equals(fromStatusCode, that.fromStatusCode)
                && Objects.equals(toStatusCode, that.toStatusCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fromStatusCode, toStatusCode);
    }
}
