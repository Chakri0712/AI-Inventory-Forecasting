# Auditing Module

## Overview
The Auditing module provides centralized logging and audit trail capabilities for the Inventory Forecasting Service. It captures and persists all significant business and API events, supporting traceability, compliance, and debugging.

## 1. Features
- Centralized audit logging for all modules (authentication, products, etc.)
- Log persistence in the `logs` table with timestamp, user, event type, endpoint, details, and correlation ID
- Simple integration via the `LogService` for any controller or service
- Transactional logging for data integrity
- Consistent, meaningful log messages for all business actions

## 2. Table Structure
- `id` (BIGINT, PK, auto-increment)
- `timestamp` (DATETIME, not null)
- `user_id` (BIGINT, nullable)
- `event_type` (VARCHAR(100), not null)
- `endpoint` (VARCHAR(255), not null)
- `details` (VARCHAR(2000), not null)
- `correlation_id` (VARCHAR(100), not null)

## 3. How to Use
- Inject `LogService` into any controller or service where you want to log an action.
- Use the `createAndSaveLog` method to log events with all relevant details (userId, eventType, endpoint, details).
- All logs are automatically persisted in the `logs` table.

## 4. How to Test
- Trigger actions in any module (e.g., register, login, create product, fetch product).
- Check the `logs` table to verify that all actions (success and failure) are being logged as expected.
- Ensure that log entries contain meaningful event types, endpoints, and details.
- Test error and edge cases to confirm that failures are also logged.

## 5. Unit Tests
- Unit tests have been written for the auditing service(s). See:
  - src/test/java/com/project/inventory/forecasting/auditing/services/LogServiceTest.java

---
