package com.project.inventory.forecasting.llm_integration.models.dtos;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Generated;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * DTO for the parsed structured output from the mock LLM.
 */
@Generated
@Data
@ToString
@SuperBuilder
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class LlmParseResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private String productName;
    private String category;
    private Integer quantity;
    private String saleDate;
    private String location;

}
