package com.project.inventory.forecasting.authentication.services;

import com.project.inventory.forecasting.authentication.enums.UserRole;
import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.authentication.repositories.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.project.inventory.forecasting.auditing.services.LogService;

@Service
public class UserService {
    private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LogService logService;

    /**
     * Registers a new user with the provided credentials and role.
     * Validates username and email uniqueness, encrypts password, and persists the user.
     *
     * @param username Unique username for the new user
     * @param email Unique email address for the new user
     * @param password Password (will be encrypted before storage)
     * @param role User role (e.g., ADMIN, USER)
     * @return UserBean entity representing the created user
     * @throws IllegalArgumentException if username or email already exists
     */
    @Transactional
    public UserBean registerUser(String username, String email, String password, UserRole role) {
        LOG.info("Registering user: {}", username);
        if (userRepository.existsByUsername(username)) {
            LOG.error("Registration failed: Username already exists: {}", username);
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            LOG.error("Registration failed: Email already exists: {}", email);
            throw new IllegalArgumentException("Email already exists");
        }
        String hashedPassword = passwordEncoder.encode(password);
        UserBean userBean = UserBean.builder()
                .username(username)
                .email(email)
                .password(hashedPassword)
                .role(role)
                .build();
        LOG.info("User registered successfully: {}", username);
        return userRepository.save(userBean);
    }

    /**
     * Finds a user by their username.
     *
     * @param username Username to search for
     * @return Optional containing the user if found, empty otherwise
     */
    public Optional<UserBean> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

	/**
     * Verifies if a raw password matches an encoded password.
     * Uses the configured PasswordEncoder to perform the check.
     *
     * @param rawPassword The plain-text password to check
     * @param encodedPassword The encoded password to compare against
     * @return true if passwords match, false otherwise
     */
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);
        LOG.info("Password check result: {}", matches);
        return matches;
    }
}
