# Adaptive Inventory Forecasting Service

This project is a modular, extensible backend for inventory management, demand forecasting, and automated purchase order generation. It leverages sales data, moving average forecasting, and AI/LLM integration to optimize stock levels and automate key business processes.

---

## System Architecture & Modules

- **Authentication**: User management, login, and role-based access control. [Read more](src/main/java/com/project/inventory/forecasting/authentication/README.md)
- **Products**: Product catalog, stock tracking, and product APIs. [Read more](src/main/java/com/project/inventory/forecasting/products/README.md)
- **Sales**: Sales recording, historical tracking, and demand forecasting. [Read more](src/main/java/com/project/inventory/forecasting/sales/README.md)
- **Orders**: Purchase order automation, order lifecycle, and inventory restocking. [Read more](src/main/java/com/project/inventory/forecasting/orders/README.md)
- **LLM Integration**: AI-powered parsing of free-form inventory data using Large Language Models. [Read more](src/main/java/com/project/inventory/forecasting/llm_integration/README.md)
- **Common**: Shared enums, base classes, utilities, and exceptions. [Read more](src/main/java/com/project/inventory/forecasting/common/README.md)
- **Auditing**: Centralized logging and audit trail for all business actions. [Read more](src/main/java/com/project/inventory/forecasting/auditing/README.md)

---

## Key Conventions
- **DTOs**: All DTOs are in the `dto` package inside each module, implement `Serializable`, and have `private static final long serialVersionUID = 1L;`.
- **Beans**: All beans implement `AbstractBean` and `Serializable`, and have `private static final long serialVersionUID = 1L;`.
- **Lombok**: Use `@Data` for automatic getter/setter generation.
- **Dependency Injection**: Use `@Autowired` for all service/repository injections.
- **Logging**: Use `private static final Logger LOG = LoggerFactory.getLogger(ClassName.class);` and log meaningful events in controllers after successful operations.
- **Exception Handling**: All endpoints have robust exception handling and return meaningful error messages.
- **Transactional**: Use `@Transactional` for all DB write operations.

---

## LLM/AI Integration
- The LLM module provides endpoints for parsing free-form inventory data using both mock and real LLM providers.
- Endpoints:
  - `POST /api/llm/mock-parse`: Mock LLM parsing for development/testing.
  - `POST /api/llm/parse`: Real LLM provider integration (e.g., Fireworks).
- All successful LLM parse operations are logged and auditable.
- See the [LLM Integration README](src/main/java/com/project/inventory/forecasting/llm_integration/README.md) for details.

---

## Testing Flow

This document describes the end-to-end testing flow for the Adaptive Inventory Forecasting Service backend. It covers how the system works as a whole, the main business processes, and how to verify correct behavior through integration and acceptance testing.

---

### **A. Initial Setup**
- Ensure the database is migrated and all tables exist (`users`, `products`, `sales_records`, `purchase_orders`, etc.).
- Create at least one product with valid `current_stock`, `reorder_threshold`, and `lead_time_days`.
- Ensure you have an ADMIN user for order automation endpoints.

---

### **B. Sales Recording & Forecasting**

#### 1. Record a Sale
- **Action:**
  - Send a `POST` request to `/api/sales` with a valid productId, saleDate, and quantity.
- **Expected Result:**
  - Product's `current_stock` decreases by the sale quantity.
  - A new record is added to `sales_records`.
  - A log entry is created for the sale.
  - If the product does not exist or stock is insufficient, an error is returned and logged.

#### 2. Forecast Recalculation
- **Action:**
  - Triggered automatically after a sale is recorded.
- **Expected Result:**
  - The system recalculates the moving average for the product (using the last N days of sales).
  - This value is used for future forecasts and order automation.

#### 3. Retrieve Forecasts
- **Action:**
  - Send a `GET` request to `/api/forecasts?start=YYYY-MM-DD&end=YYYY-MM-DD`.
- **Expected Result:**
  - Response contains forecasted daily demand for each product in the date range.
  - Forecast is based on the moving average of sales for the last N days.
  - A log entry is created for the forecast retrieval.

---

### **C. Purchase Order Automation**

#### 1. Auto-Generate Orders
- **Action:**
  - Send a `POST` request to `/api/orders/auto` (ADMIN only).
- **Expected Result:**
  - For each product where `current_stock <= reorder_threshold`, the system:
    - Calculates order quantity using forecasted demand during the lead time and safety stock.
    - Creates a new purchase order in `purchase_orders` with status `PENDING`.
    - Product stock is not changed yet.
    - Logs the order creation event.

#### 2. Receive Order
- **Action:**
  - Send a `PUT` request to `/api/orders/{id}/receive`.
- **Expected Result:**
  - The order’s status is updated to `RECEIVED`.
  - Product’s `current_stock` is increased by the order’s `quantity_ordered`.
  - A log entry is created for the order receipt.

---

### **D. Error and Edge Case Handling**
- Invalid product/order IDs: Returns 404/400 error and logs the event.
- Insufficient stock for sale: Returns 400 error and logs the event.
- Order already received: Returns 409/400 error and logs the event.
- Unauthorized access to `/api/orders/auto`: Returns 403 error and logs the event.

---

### **E. Logging and Auditing**
- All meaningful actions (sales, forecasts, order creation, order receipt, errors) are logged using the explicit logger and the LogService.
- Logs include context: product/order IDs, quantities, reasons for errors, etc.

---

### **F. Transactional Integrity**
- All DB writes (sales, orders, stock updates) are wrapped in transactions.
- If any error occurs, the transaction is rolled back and no partial updates are made.

---

### **G. Manual/Exploratory Testing**
- Use Postman, curl, or Swagger UI to:
  - Create products.
  - Record sales.
  - Retrieve forecasts.
  - Trigger and receive purchase orders.
  - Try invalid/edge cases to verify error handling and logging.
- Check logs for meaningful entries.
- Check DB for correct state after each operation.
---

## 3. System Behavior Summary

You can import all the endpoints and requests into Postman to test the system with the help of the provided JSON postman collection.
## Database Setup Instructions

### 1. Automatic Table Creation (Recommended)

When you start the Spring Boot application, it will automatically create the required tables in the database if the connection is configured correctly.

**Steps:**
1. Ensure MySQL is running on your machine.
2. Update `src/main/resources/application.yml` or `application.properties` with your database credentials:
  ```
  spring.datasource.url=jdbc:mysql://localhost:3306/inventory_forecasting
  spring.datasource.username=new_admin
  spring.datasource.password=admin123
  spring.jpa.hibernate.ddl-auto=update
  ```
3. Start the application:
  ```
  ./mvnw spring-boot:run
  ```
4. The tables will be created automatically based on the entity classes.

---

### 2. Manual Setup via MySQL Workbench

If you prefer to set up the database manually:

**Steps:**
1. Open MySQL Workbench.
2. Create a new connection:
  - Hostname: `localhost`
  - Port: `3306`
  - Username: `new_admin`
  - Password: `admin123`
3. Run the following SQL scripts to create the database and user:
  ```sql
  CREATE DATABASE inventory_forecasting;
  CREATE USER 'new_admin'@'localhost' IDENTIFIED BY 'admin123';
  GRANT ALL PRIVILEGES ON inventory_forecasting.* TO 'new_admin'@'localhost';
  FLUSH PRIVILEGES;
  ```
4. Run the following DDL scripts to create tables:

---

### DDL Scripts for Main Tables

```sql
CREATE TABLE products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255),
  category VARCHAR(255),
  currentStock INT,
  reorderThreshold INT,
  leadTimeDays INT
);

CREATE TABLE sales_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  productId VARCHAR(255),
  saleDate DATE,
  quantity INT
);

CREATE TABLE purchase_orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  productId VARCHAR(255),
  orderDate DATE,
  quantityOrdered INT,
  expectedArrivalDate DATE,
  status VARCHAR(50)
);

CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(255),
  email VARCHAR(255),
  password VARCHAR(255),
  role VARCHAR(50)
);

CREATE TABLE logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  timestamp DATETIME,
  userId VARCHAR(255),
  eventType VARCHAR(255),
  endpoint VARCHAR(255),
  details VARCHAR(2000),
  correlationId VARCHAR(255)
);

CREATE TABLE llm_parse_results (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  productName VARCHAR(255),
  category VARCHAR(255),
  quantity INT,
  saleDate VARCHAR(255),
  location VARCHAR(255)
);
```