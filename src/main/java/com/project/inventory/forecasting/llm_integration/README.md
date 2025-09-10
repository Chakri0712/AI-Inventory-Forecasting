# LLM Integration Module

This module provides integration with Large Language Models (LLMs) for parsing and interpreting inventory-related data and requests. It is part of the Adaptive Inventory Forecasting Service and is designed to support advanced automation and intelligent processing.

## 1. Endpoints
- `POST /api/llm/mock-parse`: Parse free-form text into structured fields using a mock LLM (for development/testing). Returns structured product data.
- `POST /api/llm/parse`: Parse free-form text using a real LLM provider (e.g., Fireworks). Returns structured product data.

### Example Usage
```http
POST /api/llm/mock-parse
{
  "data": "Sold 10 units of Widget A in Electronics on 2025-08-25 at Mumbai."
}

POST /api/llm/parse
{
  "data": "Sold 10 units of Widget A in Electronics on 2025-08-25 at Mumbai."
}
```

## 2. Features
- Parse inventory data and user queries using LLMs (mock and real providers).
- Extensible design for integrating different LLM providers.
- Audit logging for all successful LLM parse operations (see controller).
- Exception handling for invalid input and LLM errors.

## 3. Main Components

### Controllers
- **LlmParseController**: Handles LLM parsing endpoints. Responsible for logging meaningful events after successful operations.

### Models
- **LlmParseRequest**: DTO for LLM parse requests (field: data). Implements `Serializable`.
- **LlmParseResponse**: DTO for LLM parse responses (fields: productName, category, quantity, saleDate, location, etc.). Implements `Serializable`.

### Services
- **LlmMockParsingService**: Mock LLM parsing for development/testing.
- **LlmIntegrationService**: Real LLM provider integration.

### Config
- **LlmConfig**: Configuration for LLM provider, model, and credentials.

## 4. Logging & Audit
- All successful LLM parse operations are logged using the audit log service, with meaningful messages (not generic ones).
- Logs are created in the controller after successful operations.

## 5. Conventions
- All DTOs extend `Serializable` and have `private static final long serialVersionUID = 1L;`.
- Beans implement `AbstractBean` and have `private static final long serialVersionUID = 1L;`.
- Use Lombok's `@Data` for automatic getter/setter generation.
- Logging is performed in controllers after successful operations, using meaningful messages.
- Exception handling is present for all endpoints.

## 6. Extending
- Add new LLM providers by implementing service interfaces.
- Add new endpoints by creating controller classes.

---

**This module enables intelligent automation and advanced data parsing for inventory forecasting workflows.**
