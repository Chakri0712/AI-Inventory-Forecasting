package com.project.inventory.forecasting.llm_integration.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.inventory.forecasting.llm_integration.models.LlmParseBean;

public interface LlmParseRepository extends JpaRepository<LlmParseBean, Long> {

}
