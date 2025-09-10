package com.project.inventory.forecasting.products.models;

import com.project.inventory.forecasting.common.models.AbstractBean;

import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductBean extends AbstractBean {
	private static final long serialVersionUID = 1L;
    private String name;
    private String category;
    private Integer currentStock;
    private Integer reorderThreshold;
    private Integer leadTimeDays;
}

