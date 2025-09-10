# Authentication & Security Module

This document explains how the authentication and security features work in this module, including the registration, login, and logout flows, the main classes and DTOs, and the security mechanisms in place.

## 1. Authentication Flow: Register, Login, Logout

### Register
- **Endpoint:** `POST /api/auth/register`
- The client sends a request with username, email, password, and role (ADMIN/USER) using the `RegisterRequest` DTO.
- The system checks that the username and email are unique.
- The password is hashed using BCrypt before being stored.
- The userBean is saved to the database, and a success or error response is returned.

### Login
- **Endpoint:** `POST /api/auth/login`
- The client sends a username and password using the `LoginRequest` DTO.
- The system verifies the credentials. If valid, a JWT token is generated and returned.
- The client must include this JWT in the `Authorization: Bearer <token>` header for all protected API requests.

### Logout
- **Endpoint:** `POST /api/auth/logout`
- The client sends the JWT in the `Authorization` header.
- The system validates the token and adds it to a blacklist until it expires.
- Any future requests with this token will be rejected.

---

## 2. Main Classes, Models, and DTOs

### Controllers
- **AuthController**: Handles registration, login, and logout endpoints.

### Models
- **User**: Represents a userBean (fields: id, username, email, password, role, timestamps).
- **UserRole**: Enum for userBean roles (ADMIN, USER).

### DTOs
- **RegisterRequest**: Used for registration requests (username, email, password, role).
- **LoginRequest**: Used for login requests (username, password).
- **LoginResponse**: Used for login response (username, token, role, error).

### Services
- **UserService**: Handles userBean registration, password hashing, and userBean lookup.
- **JwtBlacklistService**: Stores blacklisted JWTs until they expire (used for logout).

### Utilities
- **JwtUtil**: Generates, validates, and parses JWT tokens.
- **JwtAuthenticationFilter**: Spring Security filter that authenticates requests using JWT and checks the blacklist.

---

## 3. Security Concepts

### Password Hashing
- Passwords are never stored in plain text. The system uses BCrypt to hash passwords before saving them.
- On login, the password provided by the userBean is hashed and compared to the stored hash.

### JWT (JSON Web Token)
- After a successful login, the server issues a signed JWT.
- The client must include this JWT in the `Authorization` header for all protected requests.
- The server checks the JWT signature and expiry on every request.
- JWTs include claims such as username and role.

### JWT Blacklist (Logout)
- When a userBean logs out, their JWT is added to a blacklist until it expires.
- The authentication filter checks the blacklist on every request. If a token is blacklisted, the request is rejected.
- This prevents reuse of tokens after logout, even if they have not yet expired.

---

## 4. How to Test
- Register a userBean using `/api/auth/register`.
- Log in using `/api/auth/login` to receive a JWT.
- Use the JWT in the `Authorization` header for any protected endpoints.
- Log out using `/api/auth/logout` (with the JWT in the header). The token will be blacklisted.
- Any further use of the same JWT will be rejected by the system.

---

## 5. Extending for Production
- For scalability, replace the in-memory blacklist with a distributed cache such as Redis.
- Consider adding features like rate limiting, account lockout, and email verification for additional security.
- Always use HTTPS in production to protect tokens in transit.

## 6. Unit Tests
- Unit tests have been written for the authentication controllers, services, and utils.
