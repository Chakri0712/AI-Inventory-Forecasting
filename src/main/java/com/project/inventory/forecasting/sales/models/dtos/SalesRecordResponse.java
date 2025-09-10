package com.project.inventory.forecasting.sales.models.dtos;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Generated;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Generated
@Data
@ToString
@SuperBuilder
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class SalesRecordResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String productId;
    private LocalDate saleDate;
    private Integer quantity;
}
