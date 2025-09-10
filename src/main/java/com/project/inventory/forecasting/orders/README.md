```markdown
# Orders Module

## Overview
The Orders module manages purchase order generation and processing for the Inventory Forecasting Service. It leverages sales forecasts to automatically determine when products need to be reordered, helping maintain optimal inventory levels and prevent stockouts.

## 1. Endpoints
- `POST /api/orders/auto` (Admin only): Automatically generates purchase orders for products that have reached their reorder threshold. Uses forecast data to calculate optimal order quantities. **Triggers order creation for all products below threshold.**
- `PUT /api/orders/{id}/receive`: Marks a purchase order as received and updates the product's inventory levels. This endpoint completes the purchase order lifecycle.

### Example Usage
```http
POST /api/orders/auto
// No body required. Triggers auto-order for all products needing restock.

PUT /api/orders/o-123/receive
// Marks order o-123 as received and updates inventory.
```

## 2. Features
- Intelligent auto-generation of purchase orders based on current stock levels, reorder thresholds, and forecast demand.
- Order quantity calculation that accounts for lead time, forecasted demand, and safety stock.
- Purchase order lifecycle management (pending → received).
- Inventory level updates when orders are received.
- Complete audit trail for all order-related actions (see logs in controller).
- Role-based access control (order generation restricted to admin users).
- Exception handling for invalid product IDs, order IDs, or business rule violations.

## 3. Main Components

### Controllers
- **PurchaseOrderController**: Handles auto-generation of orders and order receipt. Responsible for logging meaningful events after successful operations.

### Models
- **PurchaseOrderBean**: Represents a purchase order (fields: id, productId, orderDate, quantityOrdered, expectedArrivalDate, status). Implements `AbstractBean` and `Serializable`.

### DTOs (in `models/dto`)
- **PurchaseOrderResponse**: Contains purchase order data for API responses. Implements `Serializable`.

### Services
- **PurchaseOrderService**: Implements business logic for order generation and processing. Annotated with `@Transactional`.

### Repositories
- **PurchaseOrderRepository**: Data access for purchase orders.

### Enums
- **Status**: Represents the status of a purchase order (PENDING, RECEIVED).

## 4. Order Generation Algorithm
- The system evaluates each product's current stock against its reorder threshold.
- For products below the threshold, it calculates the forecasted demand during the lead time period.
- **Formula:**
  - `order_quantity = (daily_moving_average * lead_time_days) - current_stock + safety_stock`
- Safety stock is used as a buffer to minimize out-of-stock risk.
- Orders are created with status PENDING and updated to RECEIVED when inventory is restocked.

## 5. Conventions
- All DTOs extend `Serializable` and have `private static final long serialVersionUID = 1L;`.
- Beans implement `AbstractBean` and have `private static final long serialVersionUID = 1L;`.
- Use Lombok's `@Data` for automatic getter/setter generation.
- Logging is performed in controllers after successful operations, using meaningful messages.
- Exception handling is present for all endpoints.

## 6. Audit & Logging
- All order actions are logged using the audit log service, with meaningful messages (not generic ones).
- Logs are created in the controller after successful operations.

---
For more details, see the main project README and the PurchaseOrderService class for algorithm specifics.
