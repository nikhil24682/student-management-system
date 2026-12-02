package com.studentmanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "enrollment_status_transition_rules")
public class EnrollmentStatusTransitionRule {

    @EmbeddedId
    private EnrollmentStatusTransitionRuleId id;

    @Column(name = "reason_required", nullable = false)
    private boolean reasonRequired;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "built_in", nullable = false)
    private boolean builtIn;

    protected EnrollmentStatusTransitionRule() {
    }

    public String getFromStatusCode() {
        return id.getFromStatusCode();
    }

    public String getToStatusCode() {
        return id.getToStatusCode();
    }

    public boolean isReasonRequired() {
        return reasonRequired;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isBuiltIn() {
        return builtIn;
    }
}
