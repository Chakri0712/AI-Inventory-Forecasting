# Inventory Forecasting - Technical Design

## Purpose
This document captures the high-level technical design for the Inventory Forecasting service in this repository. It covers architecture, main components, data flows, API contracts, security, error handling, scaling, monitoring and testing guidance.

## System overview
- Spring Boot application exposing REST APIs for authentication and forecasting.
- Modules: authentication, products, orders, sales, llm_integration, auditing (logging).
- Persistence: relational database (configured via application.yml/properties).
- Optional LLM integration for advanced parsing / analysis.

## Design goals
- Maintainable modular code (controllers -> services -> repositories).
- Secure endpoints (JWT-based auth, blacklist support).
- Observability: structured logging, basic metrics.
- Resilient to partial failures (retry/backoff for external calls, graceful degradation for LLM).

## High-level components

- API Layer (controllers): exposes REST endpoints under `/api/*`. Responsibilities: request validation, authentication checks, and mapping to service layer.
- Service Layer: business logic, orchestration between repositories and external systems (LLM, other microservices).
- Repository Layer: data persistence using Spring Data (JPA) repositories.
- Authentication Module: JWT issuance, refresh handling, blacklist service (`JwtBlacklistService`).
- LLM Integration Module: optional connectors and parsing guides stored under `llm_integration/`.
- Auditing / Logging: `LogService` persists structured logs for important events.

## Key flows
Below are the main runtime flows; refer to `ARCH_FLOW.mmd` for a visual flowchart.

1) Authentication (login)
   - Client POSTs credentials to `/api/auth/login`.
   - `AuthController` validates credentials via `UserService` and returns JWT.
   - JWT stored client-side; blacklist used for logout/revocation.

2) Forecast request
   - Client calls `/api/forecast` with JWT.
   - Controller authenticates and forwards to `ForecastService`.
   - Service retrieves historical sales/orders/products via repositories, optionally enriches data using LLM parsing if requested.
   - Forecasting algorithm (domain code in services) runs and returns results.
   - `LogService` records request/response metadata for auditing.

3) Data ingest / background updates
   - Internal schedulers or external ETL push baseline data (orders/products/sales) into DB.
   - Services expose endpoints for batch data upload.

4) LLM flow (optional)
   - For tasks needing language parsing or advanced enrichment, `llm_integration` sends an input to configured LLM endpoint.
   - If LLM fails, service uses fallback heuristics and records the error.

## Contracts and Data shapes (examples)

- ForecastRequest
  - productIds: [long]
  - startDate: string (ISO-8601)
  - endDate: string (ISO-8601)
  - horizon: int
  - options: { useLLM: boolean }

- ForecastResponse
  - forecasts: [{ productId: long, date: string, predictedQuantity: number }]
  - meta: { modelVersion: string, computationMs: number }

## APIs (surface)
- POST /api/auth/login -> returns { token }
- POST /api/auth/logout -> revokes token via `JwtBlacklistService`
- POST /api/forecast -> returns `ForecastResponse`
- POST /api/data/orders (batch)
- POST /api/data/products (batch)

## Security
- Use HTTPS in production.
- JWT for stateless auth; short expiry for access tokens + refresh tokens if needed.
- `JwtBlacklistService` supports explicit revocation (logout / compromised token).
- Role-based authorization via `UserRole` enum (controllerMethod annotation checks).
- Validate and sanitize inputs on controllers to prevent injection.

## Error handling
- Use exception handlers (e.g., `@ControllerAdvice`) to normalize error responses.
- For external calls (LLM, other services), implement retry with exponential backoff and circuit breaker where appropriate.
- Return well-structured error objects: { code, message, details? }.

## Observability
- Structured logs via `LogsBean` and `LogService` stored in DB; ensure log rotation and retention.
- Expose basic metrics (request counts, latency, error rates) using Micrometer (optional) and wire to Prometheus/Grafana.
- Correlate logs by request-id; propagate trace ids in headers.

## Scaling and deployment
- Stateless services scale horizontally behind a load balancer.
- Database: scale vertically or move to managed DB with replicas for read-heavy workloads.
- Background jobs for heavy computation; consider queue (RabbitMQ/Kafka) for large ingest or long-running forecasts.

## Testing strategy
- Unit tests for services and repositories (existing tests under `src/test/java`).
- Integration tests that bring up an in-memory DB (H2) and test REST endpoints.
- Contract tests for LLM integration using recorded responses or a mock server.

## Quality gates
- Build: `mvn -DskipTests=false clean package`
- Lint/Static analysis: use SpotBugs/Checkstyle if desired.
- Add tests for new features; aim for deterministic unit tests.

## Risk & mitigations
- LLM flakiness: add timeouts and fallback algorithms.
- Large data volumes: use paging, batch processing, and async workers.
- Token revocation scale: if blacklist grows large, use storage optimized for TTL and lookups (Redis).

## Next steps / Improvements
- Add sequence diagrams for each API in docs.
- Add a small runbook for operational incidents (DB out, LLM down).
- Add CI pipeline steps to run tests and publish artifacts.

---
Files of interest in repo:
- `src/main/java/.../authentication/` (auth controllers, services)
- `src/main/java/.../llm_integration/` (LLM adapters and guides)
- `src/main/java/.../auditing/` (logging models & services)
