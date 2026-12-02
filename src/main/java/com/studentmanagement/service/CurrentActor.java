package com.studentmanagement.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.studentmanagement.entity.User;
import com.studentmanagement.repository.UserRepository;

@Component
public class CurrentActor {

    private final UserRepository userRepository;

    public CurrentActor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("An authenticated user is required.");
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "The authenticated account is not available."));
    }

    public boolean isAdmin() {
        return hasAuthority("ROLE_ADMIN");
    }

    public boolean isRegistrar() {
        return hasAuthority("ROLE_REGISTRAR");
    }

    public void requireAdmin() {
        if (!isAdmin()) {
            throw new AccessDeniedException("Administrator access is required.");
        }
    }

    public void requireAdminOrRegistrar() {
        if (!isAdmin() && !isRegistrar()) {
            throw new AccessDeniedException("Administrator or registrar access is required.");
        }
    }

    private boolean hasAuthority(String authority) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                        .anyMatch(granted -> authority.equals(granted.getAuthority()));
    }
}
