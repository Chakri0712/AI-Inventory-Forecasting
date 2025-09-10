package com.project.inventory.forecasting.authentication.controllers;

import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.authentication.models.dtos.LoginResponse;
import com.project.inventory.forecasting.authentication.utils.JwtUtils;
import com.project.inventory.forecasting.authentication.models.dtos.LoginRequest;
import com.project.inventory.forecasting.authentication.models.dtos.RegisterRequest;
import com.project.inventory.forecasting.authentication.services.UserService;
import com.project.inventory.forecasting.authentication.services.JwtBlacklistService;
import com.project.inventory.forecasting.auditing.services.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger LOG = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private JwtBlacklistService jwtBlacklistService;

    @Autowired
    private LogService logService;

    /**
     * Registers a new user in the system.
     * Creates a user account with the provided credentials and role.
     *
     * @param request RegisterRequest DTO containing username, email, password, and role
     * @return ResponseEntity with success message or error details
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        LOG.info("Register attempt for username: {}", request.getUsername());
        try {
            userService.registerUser(request.getUsername(), request.getEmail(), request.getPassword(), request.getRole());
            LOG.info("User registered successfully: {}", request.getUsername());
            // Audit log
            logService.createAndSaveLog(
                null, // User ID is not available at registration
                "USER_REGISTERED","/api/auth/register","User registered: " + request.getUsername()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "User registered successfully"));
        } catch (IllegalArgumentException e) {
            LOG.error("Registration failed for username: {} - {}", request.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Authenticates a user and generates a JWT token.
     * Validates credentials and returns user information with token on success.
     *
     * @param request LoginRequest DTO containing username and password
     * @return ResponseEntity with token, username, and role or error message
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        LOG.info("Login attempt for username: {}", request.getUsername());
        try {
            return userService.findByUsername(request.getUsername())
                .filter(user -> userService.checkPassword(request.getPassword(), user.getPassword()))
                .map(user -> {
                    String token = jwtUtils.generateToken(user);
                    LOG.info("Login successful for username: {}", user.getUsername());
                    logService.createAndSaveLog(user.getId(),"USER_LOGIN","/api/auth/login",
                        "User logged in: " + user.getUsername()
                    );
                    LoginResponse response = LoginResponse.builder()
                        .token(token)
                        .username(user.getUsername())
                        .role(user.getRole())
                        .build();
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    LOG.error("Login failed for username: {} - Invalid credentials", request.getUsername());
                    LoginResponse errorResponse = LoginResponse.builder()
                        .error(String.format("Invalid username or password for username: %s", request.getUsername()))
                        .build();
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
                });
        } catch (Exception e) {
            LOG.error("Unexpected error during login for username: {}", request.getUsername(), e);
            LoginResponse errorResponse = LoginResponse.builder()
                .error("An unexpected error occurred during login.")
                .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Logs out a user by blacklisting their JWT token.
     * Extracts token from request headers and adds it to blacklist until expiry.
     *
     * @param request HttpServletRequest containing the Authorization header with JWT token
     * @return ResponseEntity with success message or error details
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        try {
            String headerAuth = request.getHeader("Authorization");
            if (headerAuth == null || !headerAuth.startsWith("Bearer ")) {
                LOG.error("Logout failed: No JWT token provided");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "No JWT token provided"));
            }
            String token = headerAuth.substring(7);
            if (!jwtUtils.validateToken(token)) {
                LOG.error("Logout failed: Invalid or expired token");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Invalid or expired token"));
            }
            long expiry = jwtUtils.getExpirationMillis(token);
            jwtBlacklistService.blacklistToken(token, expiry);
            LOG.info("Logout successful. Token blacklisted until expiry.");
            // Extract userId from token if possible
            String userId = null;
            try {
                String username = jwtUtils.getUsernameFromToken(token);
                UserBean user =
                    userService.findByUsername(username).orElse(null);
                if (user != null) {
                    userId = user.getId();
                }
            } catch (Exception e) {
                // If any error occurs, just leave userId as null
            }
            // Audit log for successful logout
            logService.createAndSaveLog(
                userId, // Save userId if available
                "USER_LOGOUT",
                "/api/auth/logout",
                "User logged out. Token blacklisted."
            );
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        } catch (Exception e) {
            // Catch any unexpected exceptions and return a 500 error
            LOG.error("Unexpected error during logout", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An unexpected error occurred during logout."));
        }
    }
}
