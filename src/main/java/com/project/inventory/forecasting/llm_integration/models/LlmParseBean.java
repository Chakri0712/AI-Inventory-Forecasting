package com.project.inventory.forecasting.llm_integration.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.project.inventory.forecasting.common.models.AbstractBean;

/**
 * Bean representing a parsed LLM result. Persisted for audit and reuse.
 */
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "llm_parse_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LlmParseBean extends AbstractBean {

    private static final long serialVersionUID = 1L;
    private String productName;
    private String category;
    private Integer quantity;
    private String saleDate;
    private String location;

}
