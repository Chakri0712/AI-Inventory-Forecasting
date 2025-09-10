package com.project.inventory.forecasting.products.models.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private String category;
    private Integer currentStock;
    private Integer reorderThreshold;
    private Integer leadTimeDays;
}
