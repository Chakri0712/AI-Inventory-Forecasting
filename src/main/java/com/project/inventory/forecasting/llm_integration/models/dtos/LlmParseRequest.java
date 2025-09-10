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
 * DTO for incoming free-form text to be parsed by the mock LLM.
 */
@Generated
@Data
@ToString
@SuperBuilder
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class LlmParseRequest implements Serializable {

    private static final long serialVersionUID = 1L;
    private String data;

}
