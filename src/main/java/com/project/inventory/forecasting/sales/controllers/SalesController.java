package com.project.inventory.forecasting.sales.controllers;

import com.project.inventory.forecasting.sales.models.dtos.SalesRecordRequest;
import com.project.inventory.forecasting.sales.models.dtos.SalesRecordResponse;
import com.project.inventory.forecasting.sales.models.dtos.ForecastResponse;
import com.project.inventory.forecasting.sales.services.SalesRecordService;
import com.project.inventory.forecasting.sales.services.ForecastService;
import com.project.inventory.forecasting.auditing.services.LogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SalesController {
    private static final Logger LOG = LoggerFactory.getLogger(SalesController.class);

    @Autowired
    private SalesRecordService salesRecordService;

    @Autowired
    private ForecastService forecastService;

    @Autowired
    private LogService logService;

    /**
     * Records a sale for a product and triggers forecast recalculation.
     * @param request SalesRecordRequest DTO
     * @return SalesRecordResponse DTO
     */
    @PostMapping("/sales")
    public ResponseEntity<SalesRecordResponse> recordSale(@RequestBody SalesRecordRequest request) {
        try {
            SalesRecordResponse response = salesRecordService.recordSale(request);
            logService.createAndSaveLog(null, "SALE_RECORDED", "/api/sales", "Sale recorded for productId: " + request.getProductId());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            LOG.error("Failed to record sale for productId={}, quantity={}, saleDate={}: {}", request.getProductId(), request.getQuantity(), request.getSaleDate(), ex.getMessage(), ex);
            throw ex;
        }
    }

    /**
     * Returns forecasted demand for each product in the given date range.
     * @param start Start date (YYYY-MM-DD)
     * @param end End date (YYYY-MM-DD)
     * @return List of ForecastResponse DTOs
     */
    @GetMapping("/forecasts")
    public ResponseEntity<List<ForecastResponse>> getForecasts(@RequestParam("start") String start, @RequestParam("end") String end) {
        try {
            LocalDate startDate = LocalDate.parse(start);
            LocalDate endDate = LocalDate.parse(end);
            List<ForecastResponse> forecasts = forecastService.getForecasts(startDate, endDate);
            LOG.info("Forecasts retrieved for range: {} to {}", start, end);
            logService.createAndSaveLog(null, "FORECAST_RETRIEVED", "/api/forecasts", "Forecasts retrieved for range: " + start + " to " + end);
            return ResponseEntity.ok(forecasts);
        } catch (Exception ex) {
            LOG.error("Error retrieving forecasts for range {} to {}: {}", start, end, ex.getMessage(), ex);
            throw ex;
        }
    }
}
