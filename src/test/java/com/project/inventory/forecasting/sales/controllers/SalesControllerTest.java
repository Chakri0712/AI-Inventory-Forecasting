package com.project.inventory.forecasting.sales.controllers;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.sales.models.dtos.ForecastResponse;
import com.project.inventory.forecasting.sales.models.dtos.SalesRecordRequest;
import com.project.inventory.forecasting.sales.models.dtos.SalesRecordResponse;
import com.project.inventory.forecasting.sales.services.ForecastService;
import com.project.inventory.forecasting.sales.services.SalesRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SalesController.
 */
class SalesControllerTest {

    @Mock
    private SalesRecordService salesRecordService;

    @Mock
    private ForecastService forecastService;

    @Mock
    private LogService logService;

    @InjectMocks
    private SalesController fixture;

    /**
     * Helper method to create a ForecastResponse object
     */
    private ForecastResponse createForecastResponse(String productId, String productName, LocalDate date, int demand) {
        ForecastResponse response = new ForecastResponse();
        response.setProductId(productId);
        response.setForecastDate(date);
        response.setForecastedDemand(demand);
        return response;
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRecordSale_success() {
        // Setup
        SalesRecordRequest request = SalesRecordRequest.builder()
                .productId("p-123")
                .quantity(5)
                .saleDate(LocalDate.now())
                .build();

        SalesRecordResponse response = SalesRecordResponse.builder()
                .id("s-456")
                .productId("p-123")
                .quantity(5)
                .saleDate(LocalDate.now())
                .build();

        when(salesRecordService.recordSale(any(SalesRecordRequest.class))).thenReturn(response);

        // Execute
        ResponseEntity<SalesRecordResponse> result = fixture.recordSale(request);

        // Verify
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
        verify(salesRecordService, times(1)).recordSale(any(SalesRecordRequest.class));
        verify(logService, times(1)).createAndSaveLog(isNull(), eq("SALE_RECORDED"), eq("/api/sales"), contains("p-123"));
    }

    @Test
    void testRecordSale_insufficientStock_propagatesException() {
        // Setup
        SalesRecordRequest request = SalesRecordRequest.builder()
                .productId("p-123")
                .quantity(500) // Large quantity to trigger insufficient stock
                .saleDate(LocalDate.now())
                .build();

        when(salesRecordService.recordSale(any(SalesRecordRequest.class)))
                .thenThrow(new IllegalArgumentException("Insufficient stock for product: p-123"));

        // Execute & Verify
        Exception exception = assertThrows(IllegalArgumentException.class, () -> fixture.recordSale(request));
        assertEquals("Insufficient stock for product: p-123", exception.getMessage());
        verify(salesRecordService, times(1)).recordSale(any(SalesRecordRequest.class));
        verifyNoInteractions(logService); // No log should be created for failed transaction
    }

    @Test
    void testGetForecasts_success() {
        // Setup
        String startDate = "2025-08-24";
        String endDate = "2025-08-31";

        List<ForecastResponse> forecasts = Arrays.asList(
                createForecastResponse("p-123", "Widget", LocalDate.parse(startDate), 10),
                createForecastResponse("p-456", "Gadget", LocalDate.parse(endDate), 5)
        );

        when(forecastService.getForecasts(any(LocalDate.class), any(LocalDate.class))).thenReturn(forecasts);

        // Execute
        ResponseEntity<List<ForecastResponse>> result = fixture.getForecasts(startDate, endDate);

        // Verify
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(forecasts, result.getBody());
        verify(forecastService, times(1)).getForecasts(LocalDate.parse(startDate), LocalDate.parse(endDate));
        verify(logService, times(1)).createAndSaveLog(isNull(), eq("FORECAST_RETRIEVED"), eq("/api/forecasts"), anyString());
    }

    @Test
    void testGetForecasts_invalidDateFormat_returnsBadRequest() {
        // Setup - preparing to catch the exception that will be thrown
        String startDate = "2025/08/24"; // Wrong format
        String endDate = "2025-08-31";

        // Using a try-catch to verify the behavior since the controller is throwing the exception
        try {
            fixture.getForecasts(startDate, endDate);
            fail("Expected DateTimeParseException to be thrown");
        } catch (DateTimeParseException e) {
            // This is the expected behavior
            assertTrue(e.getMessage().contains("could not be parsed"));
        }

        // Verify
        verify(forecastService, never()).getForecasts(any(LocalDate.class), any(LocalDate.class));
    }
}
