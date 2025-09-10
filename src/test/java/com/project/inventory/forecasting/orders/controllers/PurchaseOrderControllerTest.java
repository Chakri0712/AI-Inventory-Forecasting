package com.project.inventory.forecasting.orders.controllers;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.orders.enums.Status;
import com.project.inventory.forecasting.orders.models.dtos.PurchaseOrderResponse;
import com.project.inventory.forecasting.orders.services.PurchaseOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PurchaseOrderController.
 */
class PurchaseOrderControllerTest {

    @Mock
    private PurchaseOrderService purchaseOrderService;

    @Mock
    private LogService logService;

    @InjectMocks
    private PurchaseOrderController fixture;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAutoGenerateOrders_success() {
        // Setup
        List<PurchaseOrderResponse> orders = Arrays.asList(
                PurchaseOrderResponse.builder()
                        .productId("p-123")
                        .orderDate(LocalDate.now())
                        .quantityOrdered(10)
                        .expectedArrivalDate(LocalDate.now().plusDays(5))
                        .status(Status.PENDING)
                        .build(),
                PurchaseOrderResponse.builder()
                        .productId("p-456")
                        .orderDate(LocalDate.now())
                        .quantityOrdered(5)
                        .expectedArrivalDate(LocalDate.now().plusDays(3))
                        .status(Status.PENDING)
                        .build()
        );

        when(purchaseOrderService.autoGenerateOrders()).thenReturn(orders);

        // Execute
        ResponseEntity<List<PurchaseOrderResponse>> result = fixture.autoGenerateOrders();

        // Verify
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(orders, result.getBody());
        verify(purchaseOrderService, times(1)).autoGenerateOrders();
        verify(logService, times(1)).createAndSaveLog(isNull(), eq("PURCHASE_ORDERS_AUTO_GENERATED"), eq("/api/orders/auto"), contains("Auto-generated"));
    }

    @Test
    void testAutoGenerateOrders_serviceException_propagatesException() {
        // Setup
        when(purchaseOrderService.autoGenerateOrders()).thenThrow(new RuntimeException("Database error"));

        // Execute & Verify
        Exception exception = assertThrows(RuntimeException.class, () -> fixture.autoGenerateOrders());
        assertEquals("Database error", exception.getMessage());
        verify(purchaseOrderService, times(1)).autoGenerateOrders();
        verifyNoInteractions(logService);
    }

    @Test
    void testReceiveOrder_success() {
        // Setup
        String orderId = "o-123";
        PurchaseOrderResponse response = PurchaseOrderResponse.builder()
                .productId("p-123")
                .orderDate(LocalDate.now().minusDays(5))
                .quantityOrdered(10)
                .expectedArrivalDate(LocalDate.now())
                .status(Status.RECEIVED)
                .build();

        when(purchaseOrderService.receiveOrder(orderId)).thenReturn(response);

        // Execute
        ResponseEntity<PurchaseOrderResponse> result = fixture.receiveOrder(orderId);

        // Verify
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
        verify(purchaseOrderService, times(1)).receiveOrder(orderId);
        verify(logService, times(1)).createAndSaveLog(isNull(), eq("PURCHASE_ORDER_RECEIVED"), eq("/api/orders/" + orderId + "/receive"), contains(orderId));
    }

    @Test
    void testReceiveOrder_orderNotFound_propagatesException() {
        // Setup
        String orderId = "non-existent";
        when(purchaseOrderService.receiveOrder(orderId)).thenThrow(new IllegalArgumentException("Order not found: " + orderId));

        // Execute & Verify
        Exception exception = assertThrows(IllegalArgumentException.class, () -> fixture.receiveOrder(orderId));
        assertEquals("Order not found: " + orderId, exception.getMessage());
        verify(purchaseOrderService, times(1)).receiveOrder(orderId);
        verifyNoInteractions(logService);
    }
}
