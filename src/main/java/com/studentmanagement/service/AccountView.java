package com.studentmanagement.service;

public class AccountView {

    private final Integer id;
    private final String username;
    private final String role;
    private final boolean enabled;

    public AccountView(Integer id, String username, String role, boolean enabled) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.enabled = enabled;
    }

    public Integer getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
