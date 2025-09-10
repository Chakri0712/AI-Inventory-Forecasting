# Products Module

## Overview
The Products module manages product data for the Inventory Forecasting Service. It provides endpoints for creating and retrieving product information, and integrates with the auditing module for full traceability of all business actions.

## 1. Endpoints
- `POST /api/products` (Admin only): Create a new product. Requires authentication and admin role. All creation attempts and results are logged to the audit log.
- `GET /api/products/{id}`: Retrieve product details by ID. Both successful and failed fetches are logged to the audit log.

## 2. Features
- Product creation and retrieval with validation and business logic.
- Audit logging for all product creation and fetch actions (success and failure).
- Exception handling with meaningful error responses and a global exception handler for unexpected errors.
- Endpoints protected using Spring Security. Product creation requires admin privileges; fetching requires authentication.

## 3. Security & Authorization
- JWT-based authentication is enforced for all endpoints.
- Product creation (`POST /api/products`) is restricted to users with the `ADMIN` role.
- Product retrieval (`GET /api/products/{id}`) requires authentication.
- Blacklisted tokens (after logout) are rejected for all endpoints.

## 4. How to Test
- Register/login as an admin to obtain a JWT.
- Test product creation with a valid JWT (should succeed for admin, fail for non-admin).
- Test product retrieval with a valid JWT (should succeed for authenticated users).
- Test with a blacklisted/expired JWT (should be rejected).
- Test error cases (invalid input, non-existent product) and verify error responses and audit logs.
- Check the `logs` table to verify that all actions (success and failure) are being logged as expected.

## 5. Unit Tests
- Unit tests have been written for the products controllers and services. See:
  - src/test/java/com/project/inventory/forecasting/products/controllers/ProductControllerTest.java
  - src/test/java/com/project/inventory/forecasting/products/services/ProductServiceTest.java

---
