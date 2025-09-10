package com.project.inventory.forecasting.products.services;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.authentication.repositories.UserRepository;
import com.project.inventory.forecasting.products.models.ProductBean;
import com.project.inventory.forecasting.products.models.dtos.ProductRequest;
import com.project.inventory.forecasting.products.models.dtos.ProductResponse;
import com.project.inventory.forecasting.products.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ProductService {
    private static final Logger LOG = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private LogService logService;

	@Autowired
	private UserRepository userRepository;

    /**
     * Creates a new product based on the provided request data.
     * Persists the product to the database and logs the creation.
     *
     * @param request ProductRequest DTO containing the product information
     * @return ProductResponse DTO with the created product details
     * @throws IllegalArgumentException if validation fails
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        // Create and persist a new product. Throws IllegalArgumentException if validation fails in the controller.
        LOG.info("Creating product: {}", request.getName());
        ProductBean productBean = ProductBean.builder()
                .name(request.getName())
                .category(request.getCategory())
                .currentStock(request.getCurrentStock())
                .reorderThreshold(request.getReorderThreshold())
                .leadTimeDays(request.getLeadTimeDays())
                .build();
        ProductBean saved = productRepository.save(productBean);
        LOG.info("Product created successfully: id={}, name='{}'", saved.getId(), saved.getName());
        return toResponse(saved, null);
    }

    /**
     * Retrieves a product by ID with its forecast data.
     * Logs the product fetch action and includes user ID from security context if available.
     *
     * @param id Product ID to fetch
     * @return ProductResponse DTO with product details and forecast data
     * @throws IllegalArgumentException if product with given ID is not found
     */
    public ProductResponse getProductWithForecast(String id) {
        // Fetch a product by ID. Throws IllegalArgumentException if not found (handled in controller/global handler).
        LOG.info("Fetching product with id: {}", id);
        ProductBean productBean = productRepository.findById(id).orElse(null);
        if (productBean == null) {
            LOG.error("Product not found with id: {}", id);
            throw new IllegalArgumentException("Product not found");
        }
        // Placeholder for forecast data (to be integrated with forecast module)
        String latestForecast = "Forecast data not implemented";
        return toResponse(productBean, latestForecast);
    }

    /**
     * Converts a ProductBean entity to a ProductResponse DTO.
     * Includes the latest forecast data if available.
     *
     * @param productBean The product entity to convert
     * @param latestForecast The latest forecast data for the product
     * @return ProductResponse DTO with all product details
     */
    private ProductResponse toResponse(ProductBean productBean, String latestForecast) {
        return ProductResponse.builder()
                .id(productBean.getId())
                .name(productBean.getName())
                .category(productBean.getCategory())
                .currentStock(productBean.getCurrentStock())
                .reorderThreshold(productBean.getReorderThreshold())
                .leadTimeDays(productBean.getLeadTimeDays())
                .latestForecast(latestForecast)
                .build();
    }
}
