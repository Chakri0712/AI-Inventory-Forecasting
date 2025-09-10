package com.project.inventory.forecasting.products.services;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.authentication.repositories.UserRepository;
import com.project.inventory.forecasting.products.models.ProductBean;
import com.project.inventory.forecasting.products.models.dtos.ProductRequest;
import com.project.inventory.forecasting.products.models.dtos.ProductResponse;
import com.project.inventory.forecasting.products.repositories.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private LogService logService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductService fixture;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createProduct_success() {
        ProductRequest request = ProductRequest.builder()
                .name("Widget")
                .category("Gadgets")
                .currentStock(10)
                .reorderThreshold(2)
                .leadTimeDays(5)
                .build();
        ProductBean saved = ProductBean.builder()
                .name("Widget")
                .category("Gadgets")
                .currentStock(10)
                .reorderThreshold(2)
                .leadTimeDays(5)
                .build();
        // id is auto-generated in AbstractBean; ensure it's non-null
        assertNotNull(saved.getId());
        when(productRepository.save(any(ProductBean.class))).thenReturn(saved);

        ProductResponse resp = fixture.createProduct(request);

        assertNotNull(resp);
        assertNotNull(resp.getId());
        assertEquals("Widget", resp.getName());
    verify(productRepository, times(1)).save(any(ProductBean.class));
    }

    @Test
    void getProductWithForecast_success() {
        String id = "p-2";
        ProductBean bean = ProductBean.builder().name("N").category("C").currentStock(1).reorderThreshold(1).leadTimeDays(1).build();
        when(productRepository.findById(id)).thenReturn(Optional.of(bean));

        ProductResponse resp = fixture.getProductWithForecast(id);

        assertNotNull(resp);
        assertNotNull(resp.getId());
        assertEquals("Forecast data not implemented", resp.getLatestForecast());
    verify(productRepository, times(1)).findById(id);
    }

    @Test
    void getProductWithForecast_notFound_throws() {
        String id = "missing";
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fixture.getProductWithForecast(id));
        assertEquals("Product not found", ex.getMessage());
    }
}
