package com.project.inventory.forecasting.orders.models.dtos;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Generated;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.project.inventory.forecasting.orders.enums.Status;

@Generated
@Data
@ToString
@SuperBuilder
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class PurchaseOrderResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    // Product ID for which the order was placed
    private String productId;
    // Date when the order was placed
    private LocalDate orderDate;
    // Quantity ordered
    private Integer quantityOrdered;
    // Expected arrival date for the order
    private LocalDate expectedArrivalDate;
    // Status of the order (PENDING/RECEIVED)
    private Status status;
}
