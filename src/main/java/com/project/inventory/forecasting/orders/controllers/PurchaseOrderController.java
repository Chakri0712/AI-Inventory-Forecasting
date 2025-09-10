package com.project.inventory.forecasting.orders.controllers;

import com.project.inventory.forecasting.orders.models.dtos.PurchaseOrderResponse;
import com.project.inventory.forecasting.orders.services.PurchaseOrderService;
import com.project.inventory.forecasting.auditing.services.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class PurchaseOrderController {
    private static final Logger LOG = LoggerFactory.getLogger(PurchaseOrderController.class);

    @Autowired
    private PurchaseOrderService purchaseOrderService;

	@Autowired
    private LogService logService;

    /**
     * Generates purchase orders for products needing restock (ADMIN only).
     * @return List of PurchaseOrderResponse DTOs
     */
    @PostMapping("/auto")
	@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PurchaseOrderResponse>> autoGenerateOrders() {
        try {
            List<PurchaseOrderResponse> orders = purchaseOrderService.autoGenerateOrders();
            LOG.info("Auto-generated purchase orders for low-stock products. Orders count: {}", orders.size());
            logService.createAndSaveLog(null, "PURCHASE_ORDERS_AUTO_GENERATED", "/api/orders/auto", "Auto-generated purchase orders for low-stock products.");
            return ResponseEntity.ok(orders);
        } catch (Exception ex) {
            LOG.error("Failed to auto-generate purchase orders: {}", ex.getMessage(), ex);
            throw ex;
        }
    }

    /**
     * Marks a purchase order as received and updates product stock.
     * @param id Purchase order ID
     * @return PurchaseOrderResponse DTO
     */
    @PutMapping("/{id}/receive")
    @Transactional
    public ResponseEntity<PurchaseOrderResponse> receiveOrder(@PathVariable("id") String id) {
        try {
            PurchaseOrderResponse response = purchaseOrderService.receiveOrder(id);
            LOG.info("Purchase order received and stock updated. OrderId: {}", id);
            logService.createAndSaveLog(null, "PURCHASE_ORDER_RECEIVED", "/api/orders/" + id + "/receive", "Purchase order received and stock updated. OrderId: " + id);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            LOG.error("Failed to receive purchase order. OrderId: {} Reason: {}", id, ex.getMessage(), ex);
            throw ex;
        }
    }
}
