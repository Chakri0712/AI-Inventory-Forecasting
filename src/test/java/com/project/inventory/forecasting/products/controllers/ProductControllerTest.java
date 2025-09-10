package com.project.inventory.forecasting.products.controllers;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.authentication.repositories.UserRepository;
import com.project.inventory.forecasting.products.models.dtos.ProductRequest;
import com.project.inventory.forecasting.products.models.dtos.ProductResponse;
import com.project.inventory.forecasting.products.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductControllerTest {

	@Mock
	private ProductService productService;

	@Mock
	private LogService logService;

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private ProductController fixture;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testCreateProduct_success() {
		ProductRequest request = ProductRequest.builder()
				.name("Widget")
				.category("Gadgets")
				.currentStock(100)
				.reorderThreshold(20)
				.leadTimeDays(7)
				.build();

		ProductResponse response = ProductResponse.builder()
				.id("p-123")
				.name("Widget")
				.category("Gadgets")
				.currentStock(100)
				.reorderThreshold(20)
				.leadTimeDays(7)
				.latestForecast(null)
				.build();

		when(productService.createProduct(any(ProductRequest.class))).thenReturn(response);

		ResponseEntity<?> result = fixture.createProduct(request);

		assertEquals(HttpStatus.CREATED, result.getStatusCode());
		assertEquals(response, result.getBody());
		verify(productService, times(1)).createProduct(any(ProductRequest.class));
		verify(logService, times(1)).createAndSaveLog(any(), eq("PRODUCT_CREATED"), eq("/api/products"), anyString());
	}

	@Test
	void testCreateProduct_failure_returnsBadRequest() {
		ProductRequest request = ProductRequest.builder().name("Bad").category("X").build();
		when(productService.createProduct(any(ProductRequest.class))).thenThrow(new RuntimeException("boom"));

		ResponseEntity<?> result = fixture.createProduct(request);

		assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
		verify(productService, times(1)).createProduct(any(ProductRequest.class));
	}

	@Test
	void testGetProduct_success() {
		String id = "p-555";
		ProductResponse response = ProductResponse.builder().id(id).name("Name").category("Cat").build();
		when(productService.getProductWithForecast(id)).thenReturn(response);

		ResponseEntity<?> result = fixture.getProduct(id);

		assertEquals(HttpStatus.OK, result.getStatusCode());
		assertEquals(response, result.getBody());
		verify(productService, times(1)).getProductWithForecast(id);
	}

	@Test
	void testGetProduct_notFound_returnsNotFound() {
		String id = "missing";
		when(productService.getProductWithForecast(id)).thenThrow(new IllegalArgumentException("Product not found"));

		ResponseEntity<?> result = fixture.getProduct(id);

		assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
		verify(productService, times(1)).getProductWithForecast(id);
	}
}
