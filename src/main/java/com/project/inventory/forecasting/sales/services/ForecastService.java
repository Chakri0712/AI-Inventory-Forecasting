package com.project.inventory.forecasting.sales.services;

import com.project.inventory.forecasting.common.configs.InventoryConfig;
import com.project.inventory.forecasting.sales.models.dtos.ForecastResponse;
import com.project.inventory.forecasting.sales.repositories.SalesRecordRepository;
import com.project.inventory.forecasting.products.repositories.ProductRepository;
import com.project.inventory.forecasting.products.models.ProductBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ForecastService {

    private static final Logger LOG = LoggerFactory.getLogger(ForecastService.class);

    @Autowired
    private SalesRecordRepository salesRecordRepository;

    @Autowired
    private ProductRepository productRepository;

	@Autowired
	private InventoryConfig inventoryConfig;

    /**
     * Calculates the daily moving average for a product up to a reference date.
     * @param productId The product ID
     * @param referenceDate The date up to which to calculate (exclusive)
     * @return The daily moving average
     */
    private int calculateDailyMovingAverage(String productId, LocalDate referenceDate) {
		int movingAverageDays = inventoryConfig.getMovingAverageDays();
        LocalDate windowStart = referenceDate.minusDays(movingAverageDays);
        int totalSales = salesRecordRepository.findByProductIdAndSaleDateBetween(
                productId, windowStart, referenceDate.minusDays(1))
                .stream().mapToInt(r -> r.getQuantity() == null ? 0 : r.getQuantity()).sum();
        int dailyAverage = movingAverageDays > 0 ? totalSales / movingAverageDays : 0;
        LOG.info("Product {}: totalSales={} over last {} days, dailyAverage={}", productId, totalSales, movingAverageDays, dailyAverage);
        return dailyAverage;
    }

    /**
     * Returns forecasted demand for each product in the given date range using moving average.
     * @param start Start date
     * @param end End date
     * @return List of ForecastResponse DTOs
     */
    public List<ForecastResponse> getForecasts(LocalDate start, LocalDate end) {
        List<ProductBean> products = productRepository.findAll();
        List<ForecastResponse> forecasts = new ArrayList<>();
        LOG.info("Calculating forecasts for all products from {} to {}", start, end);
        for (ProductBean product : products) {
            int dailyAverage = calculateDailyMovingAverage(product.getId(), start);
            // Forecast for each day in range
            LocalDate date = start;
            while (!date.isAfter(end)) {
                ForecastResponse resp = new ForecastResponse();
                resp.setProductId(product.getId());
                resp.setForecastDate(date);
                resp.setForecastedDemand(dailyAverage);
                forecasts.add(resp);
                date = date.plusDays(1);
            }
        }
        LOG.info("Forecast calculation complete. Total forecasts generated: {}", forecasts.size());
        return forecasts;
    }

    /**
     * Recalculates the forecast for a single product after a sale.
     * @param productId The product ID to recalculate forecast for
     */
    public void recalculateForecastForProduct(String productId) {
        LocalDate today = LocalDate.now();
        int dailyAverage = calculateDailyMovingAverage(productId, today);
        LOG.info("Forecast recalculated for product {}: dailyMovingAverage={} (referenceDate={})", productId, dailyAverage, today);
        // If you want to persist this forecast, add persistence logic here.
    }
}
