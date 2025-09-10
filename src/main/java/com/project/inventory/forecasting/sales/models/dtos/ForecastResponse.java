package com.project.inventory.forecasting.sales.models.dtos;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class ForecastResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    private String productId;
    private LocalDate forecastDate;
    private Integer forecastedDemand;
}

