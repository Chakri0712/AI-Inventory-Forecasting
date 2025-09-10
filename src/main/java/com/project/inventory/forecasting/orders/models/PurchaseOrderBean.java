package com.project.inventory.forecasting.orders.models;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import com.project.inventory.forecasting.orders.enums.Status;
import com.project.inventory.forecasting.common.models.AbstractBean;

@Table(name = "purchase_orders")
@Data
@SuperBuilder
@Entity
@NoArgsConstructor
public class PurchaseOrderBean extends AbstractBean {
    private static final long serialVersionUID = 1L;
    // Product ID for which the order is placed
    private String productId;
    // Date when the order was placed
    private LocalDate orderDate;
    // Quantity ordered
    private Integer quantityOrdered;
    // Expected arrival date for the order
    private LocalDate expectedArrivalDate;
    // Status of the order (PENDING/RECEIVED)
    @Enumerated(EnumType.STRING)
    private Status status;

}
