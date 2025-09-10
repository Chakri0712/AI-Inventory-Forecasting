# Common Module

This module provides shared components, utilities, and base classes used across the Inventory Forecasting System. It is designed to promote code reuse, consistency, and maintainability throughout the project.

## Contents
- **Enums**: Centralized definitions for roles, statuses, and other enumerations used system-wide.
- **Abstract Classes**: Base classes (e.g., `AbstractBean`) that enforce common fields and behaviors for all entity beans.
- **Utilities**: Helper classes for common operations (e.g., date/time, string manipulation, validation).
- **Constants**: Application-wide constants for configuration, error messages, etc.
- **Exceptions**: Custom exception classes for standardized error handling.

## Key Conventions
- All beans extend `AbstractBean` and implement `Serializable`.
- DTOs are placed in the `dto` package inside each module's `models` directory, and also implement `Serializable`.
- Use Lombok's `@Data` for automatic getter/setter generation.
- Enums are used for all status, type, and role fields to ensure type safety.

## Usage
Import and use the classes from the common module in your feature modules (e.g., authentication, products, sales, orders) to:
- Define entity base classes
- Share enums and constants
- Handle exceptions in a consistent way
- Use utility methods for common tasks

```