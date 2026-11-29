package com.studentmanagement.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.studentmanagement.entity.User;
import com.studentmanagement.exception.DuplicateValueException;
import com.studentmanagement.exception.ProtectedAccountException;
import com.studentmanagement.repository.UserRepository;

@Service
public class UserAccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AccountView> getAccounts() {
        return userRepository.findAll(Sort.by("username")).stream()
                .map(user -> new AccountView(
                        user.getId(), user.getUsername(), user.getRole(), user.isEnabled()))
                .toList();
    }

    @Transactional
    public void addAccount(String username, String password, String role) {
        String normalizedUsername = username.trim();
        if (!"USER".equals(role) && !"REGISTRAR".equals(role)) {
            throw new IllegalArgumentException("Only USER or REGISTRAR accounts can be created here.");
        }
        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new DuplicateValueException("username", "That username is already in use.");
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEnabled(true);
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateValueException("username", "That username is already in use.");
        }
    }

    @Transactional
    public void toggleAccountEnabled(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if ("ADMIN".equals(user.getRole())) {
            throw new ProtectedAccountException();
        }
        user.setEnabled(!user.isEnabled());
    }
}
