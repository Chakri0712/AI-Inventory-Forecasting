package com.project.inventory.forecasting.authentication.services;

import com.project.inventory.forecasting.authentication.enums.UserRole;
import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.authentication.repositories.UserRepository;
import com.project.inventory.forecasting.auditing.services.LogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LogService logService;

    @InjectMocks
    private UserService fixture;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerUser_success() {
        // Arrange
        String username = "john";
        String email = "john@example.com";
        String password = "plain";
        String hashed = "hashed";
        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn(hashed);
        UserBean saved = UserBean.builder().id("u-1").username(username).email(email).password(hashed).role(UserRole.USER).build();
        when(userRepository.save(any(UserBean.class))).thenReturn(saved);

        // Act
        UserBean result = fixture.registerUser(username, email, password, UserRole.USER);

        // Assert
        assertNotNull(result);
        assertEquals("u-1", result.getId());
        verify(passwordEncoder, times(1)).encode(password);
        verify(userRepository, times(1)).save(any(UserBean.class));
    }

    @Test
    void registerUser_usernameExists_throws() {
        String username = "dup";
        when(userRepository.existsByUsername(username)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> fixture.registerUser(username, "e@e.com", "p", UserRole.USER));
        assertEquals("Username already exists", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_emailExists_throws() {
        String email = "exists@e.com";
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> fixture.registerUser("name", email, "p", UserRole.ADMIN));
        assertEquals("Email already exists", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void checkPassword_delegatesToEncoder() {
        when(passwordEncoder.matches("raw", "enc")).thenReturn(true);
        boolean result = fixture.checkPassword("raw", "enc");
        assertTrue(result);
        verify(passwordEncoder, times(1)).matches("raw", "enc");
    }
}
