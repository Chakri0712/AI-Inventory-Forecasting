package com.project.inventory.forecasting.llm_integration.configs;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;
import lombok.Generated;

@Generated
@Configuration
@ConfigurationProperties(prefix = "fireworks.api")
@Data
public class LlmConfig {
	private String url;
	private String token;
	private String defaultModel;
}
