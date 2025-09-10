package com.project.inventory.forecasting.orders.services;

import com.project.inventory.forecasting.orders.models.PurchaseOrderBean;
import com.project.inventory.forecasting.orders.models.dtos.PurchaseOrderResponse;
import com.project.inventory.forecasting.orders.repositories.PurchaseOrderRepository;
import com.project.inventory.forecasting.products.models.ProductBean;
import com.project.inventory.forecasting.products.repositories.ProductRepository;
import com.project.inventory.forecasting.sales.services.ForecastService;
import com.project.inventory.forecasting.sales.models.dtos.ForecastResponse;
import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.orders.enums.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PurchaseOrderService {
    private static final Logger LOG = LoggerFactory.getLogger(PurchaseOrderService.class);
    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ForecastService forecastService;
    @Autowired
    private LogService logService;

    /**
     * Auto-generates purchase orders for products needing restock.
     * @return List of PurchaseOrderResponse DTOs
     */
    @Transactional
    public List<PurchaseOrderResponse> autoGenerateOrders() {
        List<ProductBean> products = productRepository.findAll();
        List<PurchaseOrderResponse> responses = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LOG.info("Starting auto-generation of purchase orders for all products.");
        for (ProductBean product : products) {
            if (product.getCurrentStock() <= product.getReorderThreshold()) {
                // Calculate forecasted demand during lead time
                int leadTime = product.getLeadTimeDays();
                LocalDate forecastStart = today;
                LocalDate forecastEnd = today.plusDays(leadTime - 1);
                List<ForecastResponse> forecasts = forecastService.getForecasts(forecastStart, forecastEnd);
                int forecastedDemand = forecasts.stream()
                        .filter(f -> f.getProductId().equals(product.getId()))
                        .mapToInt(ForecastResponse::getForecastedDemand).sum();
                int safetyStock = 5; // Example buffer, can be made configurable
                int orderQty = forecastedDemand - product.getCurrentStock() + safetyStock;
                if (orderQty > 0) {
                    PurchaseOrderBean order = PurchaseOrderBean.builder()
                            .id(UUID.randomUUID().toString())
                            .productId(product.getId())
                            .orderDate(today)
                            .quantityOrdered(orderQty)
                            .expectedArrivalDate(today.plusDays(leadTime))
                            .status(Status.PENDING)
                            .build();
                    purchaseOrderRepository.save(order);
                    LOG.info("Purchase order created: orderId={}, productId={}, quantityOrdered={}, expectedArrivalDate={}", order.getId(), order.getProductId(), order.getQuantityOrdered(), order.getExpectedArrivalDate());
                    // Build response
					PurchaseOrderResponse resp = PurchaseOrderResponse.builder()
						.productId(order.getProductId())
						.orderDate(order.getOrderDate())
						.quantityOrdered(order.getQuantityOrdered())
						.expectedArrivalDate(order.getExpectedArrivalDate())
						.status(order.getStatus())
						.build();
					responses.add(resp);
				} else {
					LOG.warn("No order needed for product {} (currentStock={}, forecastedDemand={}, safetyStock={})", product.getId(), product.getCurrentStock(), forecastedDemand, safetyStock);
                }
            }
        }
        LOG.info("Auto-generation of purchase orders complete. Total orders created: {}", responses.size());
        return responses;
    }

    /**
     * Marks a purchase order as received and updates product stock.
     * @param id Purchase order ID
     * @return PurchaseOrderResponse DTO
     */
    @Transactional
    public PurchaseOrderResponse receiveOrder(String id) {
        PurchaseOrderBean order = purchaseOrderRepository.findById(id).orElse(null);
        if (order == null) {
            LOG.warn("Attempted to receive non-existent purchase order: {}", id);
            throw new IllegalArgumentException("Order not found: " + id);
        }
        if (order.getStatus() == Status.RECEIVED) {
            LOG.warn("Attempted to receive already received order: {}", id);
            throw new IllegalStateException("Order already received: " + id);
        }
        // Update product stock
        ProductBean product = productRepository.findById(order.getProductId()).orElse(null);
        if (product == null) {
            LOG.error("Product not found for order: {} (productId={})", id, order.getProductId());
            throw new IllegalArgumentException("Product not found for order: " + id);
        }
        product.setCurrentStock(product.getCurrentStock() + order.getQuantityOrdered());
        productRepository.save(product);
        // Update order status
        order.setStatus(Status.RECEIVED);
        purchaseOrderRepository.save(order);
        LOG.info("Purchase order marked as received: orderId={}, productId={}, quantityAdded={}", id, order.getProductId(), order.getQuantityOrdered());
        // Build response
		return PurchaseOrderResponse.builder()
			.productId(order.getProductId())
			.orderDate(order.getOrderDate())
			.quantityOrdered(order.getQuantityOrdered())
			.expectedArrivalDate(order.getExpectedArrivalDate())
			.status(order.getStatus())
			.build();
	}
}
