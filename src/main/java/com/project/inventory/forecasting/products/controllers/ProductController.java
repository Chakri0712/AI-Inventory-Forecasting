package com.project.inventory.forecasting.products.controllers;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.authentication.repositories.UserRepository;
import com.project.inventory.forecasting.products.models.dtos.ProductRequest;
import com.project.inventory.forecasting.products.models.dtos.ProductResponse;
import com.project.inventory.forecasting.products.services.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private static final Logger LOG = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private LogService logService;

	@Autowired
	private UserRepository userRepository;

    /**
     * Creates a new product in the system (ADMIN only).
     *
     * @param request ProductRequest DTO containing product details
     * @return ResponseEntity with the created ProductResponse or error message
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest request) {
        LOG.info("ADMIN requested to create a new product: name='{}', category='{}'", request.getName(), request.getCategory());
        try {
            ProductResponse response = productService.createProduct(request);
            LOG.info("Product creation successful: id={}, name='{}'", response.getId(), response.getName());
            // Try to get userId from the security context if available
            String userId = null;
            // Audit log for product creation
            logService.createAndSaveLog(
                userId, // Save userId if available
                "PRODUCT_CREATED",
                "/api/products",
                String.format("Product created: id=%s, name='%s'", response.getId(), response.getName())
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            LOG.error("Failed to create product: name='{}', category='{}', error={}", request.getName(), request.getCategory(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Retrieves product details by ID, including forecast data if available.
     *
     * @param id Product ID to fetch
     * @return ResponseEntity with ProductResponse or error message
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable String id) {
        LOG.info("Fetching product details for id={}", id);
        try {
            ProductResponse response = productService.getProductWithForecast(id);
            LOG.info("Product details returned: id={}, name='{}'", response.getId(), response.getName());
			logService.createAndSaveLog(
				null,
				"PRODUCT_FETCHED",
				"ProductService.getProductWithForecast",
				"Product found with id: " + id
			);
			return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOG.error("Failed to fetch product: id={}, error={}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
	}
}
