package com.project.inventory.forecasting.common.configs;

import lombok.Data;
import lombok.Generated;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Generated
@Configuration
@ConfigurationProperties(prefix = "inventory.forecast")
@Data
public class InventoryConfig {
    private int movingAverageDays;
	private int jwtExpiryTime;
	private String jwtSecret;
}
