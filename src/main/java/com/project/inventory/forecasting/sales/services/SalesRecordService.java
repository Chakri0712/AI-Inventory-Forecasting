package com.project.inventory.forecasting.sales.services;

import com.project.inventory.forecasting.sales.models.dtos.SalesRecordRequest;
import com.project.inventory.forecasting.sales.models.dtos.SalesRecordResponse;
import com.project.inventory.forecasting.sales.models.SalesRecordBean;
import com.project.inventory.forecasting.sales.repositories.SalesRecordRepository;
import com.project.inventory.forecasting.products.repositories.ProductRepository;
import com.project.inventory.forecasting.products.models.ProductBean;
import com.project.inventory.forecasting.auditing.services.LogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class SalesRecordService {
    private static final Logger LOG = LoggerFactory.getLogger(SalesRecordService.class);

    @Autowired
    private SalesRecordRepository salesRecordRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private LogService logService;

	@Autowired
	private ForecastService forecastService;

    /**
     * Records a sale for a product, updates stock, and saves the sales record.
     *
     * @param request SalesRecordRequest DTO
     * @return SalesRecordResponse DTO
     */
    @Transactional
    public SalesRecordResponse recordSale(SalesRecordRequest request) {
        // Validate product exists
        ProductBean product = productRepository.findById(request.getProductId()).orElse(null);
        if (product == null) {
            LOG.warn("Attempted to record sale for non-existent product: {}", request.getProductId());
            logService.createAndSaveLog(null, "SALE_RECORD_FAILED", "SalesRecordService.recordSale", "Product not found: " + request.getProductId());
            throw new IllegalArgumentException("Product not found: " + request.getProductId());
        }
        // Decrease stock
        if (product.getCurrentStock() < request.getQuantity()) {
            LOG.warn("Insufficient stock for product {}. Requested: {}, Available: {}", request.getProductId(), request.getQuantity(), product.getCurrentStock());
            logService.createAndSaveLog(null, "SALE_RECORD_FAILED", "SalesRecordService.recordSale", "Insufficient stock for product: " + request.getProductId());
            throw new IllegalArgumentException("Insufficient stock for product: " + request.getProductId());
        }
        product.setCurrentStock(product.getCurrentStock() - request.getQuantity());
        productRepository.save(product);
        // Save sales record
        SalesRecordBean salesRecord = SalesRecordBean.builder()
                .productId(request.getProductId())
                .saleDate(request.getSaleDate())
                .quantity(request.getQuantity())
                .build();
        salesRecord = salesRecordRepository.save(salesRecord);
        LOG.info("Sale recorded in DB: saleId={}, productId={}, quantity={}, saleDate={}", salesRecord.getId(), salesRecord.getProductId(), salesRecord.getQuantity(), salesRecord.getSaleDate());
		LOG.info("Forecast recalculation triggered for productId={}", request.getProductId());
		forecastService.recalculateForecastForProduct(request.getProductId());
        // Build response
		return SalesRecordResponse.builder()
			.id(salesRecord.getId())
			.productId(salesRecord.getProductId())
			.saleDate(salesRecord.getSaleDate())
			.quantity(salesRecord.getQuantity())
			.build();
	}
}
