package com.studentmanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "student_status_definitions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_status_definitions_name", columnNames = "name")
})
public class StudentStatusDefinition {

    @Id
    @Column(length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "built_in", nullable = false)
    private boolean builtIn;

    protected StudentStatusDefinition() {
    }

    public StudentStatusDefinition(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.active = true;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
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
