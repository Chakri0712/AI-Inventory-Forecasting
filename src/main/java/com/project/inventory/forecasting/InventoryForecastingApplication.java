package com.project.inventory.forecasting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class InventoryForecastingApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryForecastingApplication.class, args);
		System.out.println("Inventory Forecasting Service Started");
	}

}
