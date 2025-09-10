package com.project.inventory.forecasting.orders.services;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.orders.enums.Status;
import com.project.inventory.forecasting.orders.models.PurchaseOrderBean;
import com.project.inventory.forecasting.orders.models.dtos.PurchaseOrderResponse;
import com.project.inventory.forecasting.orders.repositories.PurchaseOrderRepository;
import com.project.inventory.forecasting.products.models.ProductBean;
import com.project.inventory.forecasting.products.repositories.ProductRepository;
import com.project.inventory.forecasting.sales.models.dtos.ForecastResponse;
import com.project.inventory.forecasting.sales.services.ForecastService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PurchaseOrderService.
 */
class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ForecastService forecastService;

    @Mock
    private LogService logService;

    @InjectMocks
    private PurchaseOrderService fixture;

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
    void autoGenerateOrders_lowStockProducts_createsOrders() {
        // Setup
        LocalDate today = LocalDate.now();
        
        // Create two products, one below threshold, one above
        ProductBean lowStockProduct = ProductBean.builder()
                .name("Widget")
                .currentStock(5)
                .reorderThreshold(10)
                .leadTimeDays(5)
                .build();
        lowStockProduct.setId("p-123");
        
        ProductBean adequateStockProduct = ProductBean.builder()
                .name("Gadget")
                .currentStock(50)
                .reorderThreshold(20)
                .leadTimeDays(3)
                .build();
        adequateStockProduct.setId("p-456");
        
        List<ProductBean> products = Arrays.asList(lowStockProduct, adequateStockProduct);
        
        // Setup forecast responses
        List<ForecastResponse> forecasts = Arrays.asList(
                createForecastResponse("p-123", "Widget", today.plusDays(1), 2),
                createForecastResponse("p-123", "Widget", today.plusDays(2), 3)
        );
        
        when(productRepository.findAll()).thenReturn(products);
        when(forecastService.getForecasts(any(LocalDate.class), any(LocalDate.class))).thenReturn(forecasts);
        when(purchaseOrderRepository.save(any(PurchaseOrderBean.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Execute
        List<PurchaseOrderResponse> results = fixture.autoGenerateOrders();
        
        // Verify
        assertNotNull(results);
        assertEquals(1, results.size()); // Only one product should have an order
        
        PurchaseOrderResponse order = results.get(0);
        assertEquals("p-123", order.getProductId());
        assertEquals(Status.PENDING, order.getStatus());
        assertTrue(order.getQuantityOrdered() > 0);
        
        // Verify repository interactions
        verify(productRepository, times(1)).findAll();
        verify(forecastService, times(1)).getForecasts(any(LocalDate.class), any(LocalDate.class));
        verify(purchaseOrderRepository, times(1)).save(any(PurchaseOrderBean.class));
    }

    @Test
    void autoGenerateOrders_allProductsAdequateStock_returnsEmptyList() {
        // Setup
        ProductBean product1 = ProductBean.builder()
                .name("Widget")
                .currentStock(50)
                .reorderThreshold(20)
                .leadTimeDays(5)
                .build();
        product1.setId("p-123");
        
        ProductBean product2 = ProductBean.builder()
                .name("Gadget")
                .currentStock(100)
                .reorderThreshold(50)
                .leadTimeDays(3)
                .build();
        product2.setId("p-456");
        
        List<ProductBean> products = Arrays.asList(product1, product2);
        
        when(productRepository.findAll()).thenReturn(products);
        
        // Execute
        List<PurchaseOrderResponse> results = fixture.autoGenerateOrders();
        
        // Verify
        assertNotNull(results);
        assertTrue(results.isEmpty());
        
        verify(productRepository, times(1)).findAll();
        verify(purchaseOrderRepository, never()).save(any(PurchaseOrderBean.class));
    }

    @Test
    void receiveOrder_validOrder_updatesProductStock() {
        // Setup
        String orderId = "o-123";
        String productId = "p-123";
        int quantityOrdered = 10;
        
        PurchaseOrderBean order = PurchaseOrderBean.builder()
                .id(orderId)
                .productId(productId)
                .orderDate(LocalDate.now().minusDays(5))
                .quantityOrdered(quantityOrdered)
                .expectedArrivalDate(LocalDate.now())
                .status(Status.PENDING)
                .build();
        
        ProductBean product = ProductBean.builder()
                .name("Widget")
                .currentStock(5)
                .reorderThreshold(10)
                .leadTimeDays(5)
                .build();
        product.setId(productId);
        
        when(purchaseOrderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(purchaseOrderRepository.save(any(PurchaseOrderBean.class))).thenReturn(order);
        when(productRepository.save(any(ProductBean.class))).thenReturn(product);
        
        // Execute
        PurchaseOrderResponse result = fixture.receiveOrder(orderId);
        
        // Verify
        assertNotNull(result);
        assertEquals(productId, result.getProductId());
        assertEquals(Status.RECEIVED, result.getStatus());
        assertEquals(quantityOrdered, result.getQuantityOrdered());
        
        // Verify product stock was updated
        assertEquals(15, product.getCurrentStock()); // 5 + 10 = 15
        
        verify(purchaseOrderRepository, times(1)).findById(orderId);
        verify(productRepository, times(1)).findById(productId);
        verify(purchaseOrderRepository, times(1)).save(any(PurchaseOrderBean.class));
        verify(productRepository, times(1)).save(any(ProductBean.class));
    }

    @Test
    void receiveOrder_orderNotFound_throws() {
        // Setup
        String orderId = "non-existent";
        when(purchaseOrderRepository.findById(orderId)).thenReturn(Optional.empty());
        
        // Execute & Verify
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fixture.receiveOrder(orderId));
        assertEquals("Order not found: " + orderId, ex.getMessage());
        
        verify(purchaseOrderRepository, times(1)).findById(orderId);
        verifyNoInteractions(productRepository);
    }

    @Test
    void receiveOrder_productNotFound_throws() {
        // Setup
        String orderId = "o-123";
        String productId = "non-existent";
        
        PurchaseOrderBean order = PurchaseOrderBean.builder()
                .id(orderId)
                .productId(productId)
                .orderDate(LocalDate.now().minusDays(5))
                .quantityOrdered(10)
                .expectedArrivalDate(LocalDate.now())
                .status(Status.PENDING)
                .build();
        
        when(purchaseOrderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        
        // Execute & Verify
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fixture.receiveOrder(orderId));
        assertEquals("Product not found for order: " + orderId, ex.getMessage());
        
        verify(purchaseOrderRepository, times(1)).findById(orderId);
        verify(productRepository, times(1)).findById(productId);
        verify(purchaseOrderRepository, never()).save(any(PurchaseOrderBean.class));
        verify(productRepository, never()).save(any(ProductBean.class));
    }
}
