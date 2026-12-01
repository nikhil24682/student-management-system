package com.studentmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.studentmanagement.entity.User;
import com.studentmanagement.exception.ProtectedAccountException;
import com.studentmanagement.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserAccountServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserAccountService accountService;

    @Test
    void accountCreationStoresOnlyEncodedPasswordAndAllowedRole() {
        when(userRepository.findByUsername("registrar")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("initial-password")).thenReturn("encoded-password");

        accountService.addAccount(" registrar ", "initial-password", "REGISTRAR");

        ArgumentCaptor<User> accountCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(accountCaptor.capture());
        User account = accountCaptor.getValue();
        assertEquals("registrar", account.getUsername());
        assertEquals("encoded-password", account.getPassword());
        assertEquals("REGISTRAR", account.getRole());
        assertTrue(account.isEnabled());
    }

    @Test
    void administratorAccountCannotBeDisabled() {
        User administrator = new User(1, "admin", "encoded", "ADMIN", true);
        when(userRepository.findById(1)).thenReturn(Optional.of(administrator));

        assertThrows(ProtectedAccountException.class,
                () -> accountService.toggleAccountEnabled(1));

        assertTrue(administrator.isEnabled());
        verify(userRepository, never()).save(any());
    }

    @Test
    void administratorRoleCannotBeCreatedThroughAccountService() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.addAccount("new-admin", "password", "ADMIN"));

        verify(userRepository, never()).saveAndFlush(any());
    }
}
