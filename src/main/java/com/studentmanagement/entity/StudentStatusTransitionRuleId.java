package com.studentmanagement.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class StudentStatusTransitionRuleId implements Serializable {

    @Column(name = "from_status_code", length = 50)
    private String fromStatusCode;

    @Column(name = "to_status_code", length = 50)
    private String toStatusCode;

    protected StudentStatusTransitionRuleId() {
    }

    public StudentStatusTransitionRuleId(String fromStatusCode, String toStatusCode) {
        this.fromStatusCode = fromStatusCode;
        this.toStatusCode = toStatusCode;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StudentStatusTransitionRuleId that)) {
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
