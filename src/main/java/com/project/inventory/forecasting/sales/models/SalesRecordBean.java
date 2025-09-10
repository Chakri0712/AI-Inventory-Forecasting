package com.project.inventory.forecasting.sales.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

import com.project.inventory.forecasting.common.models.AbstractBean;

@Data
@SuperBuilder
@Entity
@NoArgsConstructor
@Table(name = "sales_records")
public class SalesRecordBean extends AbstractBean {
    private static final long serialVersionUID = 1L;
    private String productId;
    private LocalDate saleDate;
    private Integer quantity;
}
