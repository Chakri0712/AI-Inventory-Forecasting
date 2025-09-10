package com.project.inventory.forecasting.sales.services;

import com.project.inventory.forecasting.common.configs.InventoryConfig;
import com.project.inventory.forecasting.products.models.ProductBean;
import com.project.inventory.forecasting.products.repositories.ProductRepository;
import com.project.inventory.forecasting.sales.models.SalesRecordBean;
import com.project.inventory.forecasting.sales.models.dtos.ForecastResponse;
import com.project.inventory.forecasting.sales.repositories.SalesRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ForecastService.
 */
class ForecastServiceTest {

    @Mock
    private SalesRecordRepository salesRecordRepository;

    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private InventoryConfig inventoryConfig;

    @InjectMocks
    private ForecastService fixture;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(inventoryConfig.getMovingAverageDays()).thenReturn(30);
    }

    @Test
    void getForecasts_withSalesData_returnsValidForecasts() {
        // Setup
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(7);
        
        ProductBean product1 = ProductBean.builder()
                .name("Widget")
                .category("Gadgets")
                .build();
        product1.setId("p-123");
        
        ProductBean product2 = ProductBean.builder()
                .name("Gadget")
                .category("Electronics")
                .build();
        product2.setId("p-456");
        
        List<ProductBean> products = Arrays.asList(product1, product2);
        
        List<SalesRecordBean> product1Sales = Arrays.asList(
                SalesRecordBean.builder()
                        .productId("p-123")
                        .quantity(10)
                        .saleDate(start.minusDays(5))
                        .build(),
                SalesRecordBean.builder()
                        .productId("p-123")
                        .quantity(15)
                        .saleDate(start.minusDays(3))
                        .build()
        );
        
        List<SalesRecordBean> product2Sales = Arrays.asList(
                SalesRecordBean.builder()
                        .productId("p-456")
                        .quantity(5)
                        .saleDate(start.minusDays(7))
                        .build(),
                SalesRecordBean.builder()
                        .productId("p-456")
                        .quantity(8)
                        .saleDate(start.minusDays(2))
                        .build()
        );
        
        when(productRepository.findAll()).thenReturn(products);
        when(salesRecordRepository.findByProductId("p-123")).thenReturn(product1Sales);
        when(salesRecordRepository.findByProductId("p-456")).thenReturn(product2Sales);
        
        // Execute
        List<ForecastResponse> forecasts = fixture.getForecasts(start, end);
        
        // Verify
        assertNotNull(forecasts);
        assertFalse(forecasts.isEmpty());
        
        // Each product should have forecasts for each day in the range
        int expectedForecasts = products.size() * (int) (java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1);
        assertEquals(expectedForecasts, forecasts.size());
        
        // Verify forecasts contain expected products
        assertTrue(forecasts.stream().anyMatch(f -> f.getProductId().equals("p-123")));
        assertTrue(forecasts.stream().anyMatch(f -> f.getProductId().equals("p-456")));
        
        // Verify forecast dates are within range
        for (ForecastResponse forecast : forecasts) {
            assertTrue(!forecast.getForecastDate().isBefore(start) && !forecast.getForecastDate().isAfter(end));
        }
    }

    @Test
    void getForecasts_noProducts_returnsEmptyList() {
        // Setup
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(7);
        
        when(productRepository.findAll()).thenReturn(Collections.emptyList());
        
        // Execute
        List<ForecastResponse> forecasts = fixture.getForecasts(start, end);
        
        // Verify
        assertNotNull(forecasts);
        assertTrue(forecasts.isEmpty());
        
        verify(productRepository, times(1)).findAll();
        verifyNoInteractions(salesRecordRepository);
    }

    @Test
    void getForecasts_noSalesData_returnsZeroForecasts() {
        // Setup
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(7);
        
        ProductBean product = ProductBean.builder()
                .name("Widget")
                .category("Gadgets")
                .build();
        product.setId("p-123");
        
        List<ProductBean> products = Collections.singletonList(product);
        
        when(productRepository.findAll()).thenReturn(products);
        when(salesRecordRepository.findByProductId("p-123")).thenReturn(Collections.emptyList());
        
        // Execute
        List<ForecastResponse> forecasts = fixture.getForecasts(start, end);
        
        // Verify
        assertNotNull(forecasts);
        assertFalse(forecasts.isEmpty());
        
        // Each forecast should have zero demand due to no sales data
        for (ForecastResponse forecast : forecasts) {
            assertEquals(0, forecast.getForecastedDemand());
        }
    }
    
    @Test
    void recalculateForecastForProduct_validProduct_succeeds() {
        // Setup
        String productId = "p-123";
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(30);
        LocalDate end = today.minusDays(1);
        
        // Execute
        fixture.recalculateForecastForProduct(productId);
        
        // Verify - testing that findByProductIdAndSaleDateBetween was called instead of findByProductId
        verify(salesRecordRepository, times(1)).findByProductIdAndSaleDateBetween(eq(productId), any(LocalDate.class), any(LocalDate.class));
    }
}
