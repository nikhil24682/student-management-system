package com.studentmanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "student_status_transition_rules")
public class StudentStatusTransitionRule {

    @EmbeddedId
    private StudentStatusTransitionRuleId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("fromStatusCode")
    @JoinColumn(name = "from_status_code", nullable = false,
            foreignKey = @ForeignKey(name = "fk_student_status_rule_from"))
    private StudentStatusDefinition fromStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("toStatusCode")
    @JoinColumn(name = "to_status_code", nullable = false,
            foreignKey = @ForeignKey(name = "fk_student_status_rule_to"))
    private StudentStatusDefinition toStatus;

    @Column(name = "reason_required", nullable = false)
    private boolean reasonRequired;

    @Column(name = "transition_mode", nullable = false, length = 20)
    private String transitionMode;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "built_in", nullable = false)
    private boolean builtIn;

    protected StudentStatusTransitionRule() {
    }

    public StudentStatusTransitionRule(StudentStatusDefinition fromStatus,
                                       StudentStatusDefinition toStatus,
                                       boolean reasonRequired) {
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.id = new StudentStatusTransitionRuleId(
                fromStatus.getCode(), toStatus.getCode());
        this.reasonRequired = reasonRequired;
        this.transitionMode = "DIRECT";
        this.active = true;
    }

    public StudentStatusDefinition getFromStatus() {
        return fromStatus;
    }

    public StudentStatusDefinition getToStatus() {
        return toStatus;
    }

    public boolean isReasonRequired() {
        return reasonRequired;
    }

    public String getTransitionMode() {
        return transitionMode;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isBuiltIn() {
        return builtIn;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
