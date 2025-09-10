```markdown
# Sales Module

## Overview
The Sales module provides functionality for recording sales data and generating demand forecasts for the Inventory Forecasting Service. This module is central to the system's core purpose, tracking historical sales and using that data to predict future product demand through forecasting algorithms.

## 1. Endpoints
- `POST /api/sales`: Record a new sale for a product. Each recorded sale includes product ID, quantity sold, and sale date. This endpoint is used to build the historical sales data that powers the forecasting system. **Triggers forecast recalculation for the product.**
- `GET /api/forecasts?start=YYYY-MM-DD&end=YYYY-MM-DD`: Retrieve demand forecasts for all products within a specified date range. Forecasts are calculated using a moving average algorithm based on recent sales data.

### Example Usage
```http
POST /api/sales
{
  "productId": "p-123",
  "quantity": 5,
  "saleDate": "2025-08-25"
}

GET /api/forecasts?start=2025-08-25&end=2025-09-01
```

## 2. Features
- Sales recording with validation, transactional boundaries, and auditing integration.
- Time-series demand forecasting using a moving average algorithm (N-day window, configurable).
- Date range-based forecast retrieval.
- **Automatic forecast recalculation after each new sale is recorded.**
- Complete audit trail for all sales and forecast retrievals (see logs in controller).
- Exception handling for invalid product IDs, dates, or quantities.

## 3. Main Components

### Controllers
- **SalesController**: Handles recording sales and retrieving forecasts. Responsible for logging meaningful events after successful operations.

### Models
- **SalesRecordBean**: Represents a sales record (fields: id, productId, quantity, saleDate). Implements `AbstractBean` and `Serializable`.

### DTOs (in `models/dto`)
- **SalesRecordRequest**: Used for sales record creation (productId, quantity, saleDate). Implements `Serializable`.
- **SalesRecordResponse**: Response for sales record creation. Implements `Serializable`.
- **ForecastResponse**: Contains forecast data (productId, forecastDate, forecastedDemand). Implements `Serializable`.

### Services
- **SalesRecordService**: Handles sales record creation, validation, and triggers forecast recalculation. Annotated with `@Transactional`.
- **ForecastService**: Calculates demand forecasts based on historical sales data.

### Repositories
- **SalesRecordRepository**: Data access for sales records.

## 4. Forecasting Algorithm
- The system uses a moving average approach to forecast product demand.
- For each product, it calculates the average daily sales over a configurable time period (e.g., 30 days).
- This daily average is then projected forward to predict future demand for the requested date range.
- **Formula:**
  - `moving_average = total_sales_in_N_days / N`
  - `forecasted_demand = moving_average * number_of_days_in_requested_range`

## 5. Conventions
- All DTOs extend `Serializable` and have `private static final long serialVersionUID = 1L;`.
- Beans implement `AbstractBean` and have `private static final long serialVersionUID = 1L;`.
- Use Lombok's `@Data` for automatic getter/setter generation.
- Logging is performed in controllers after successful operations, using meaningful messages.
- Exception handling is present for all endpoints.

## 6. Audit & Logging
- All sales and forecast actions are logged using the audit log service, with meaningful messages (not generic ones).
- Logs are created in the controller after successful operations.

---
For more details, see the main project README and the ForecastService class for algorithm specifics.
