package com.project.inventory.forecasting.sales.repositories;

import com.project.inventory.forecasting.sales.models.SalesRecordBean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalesRecordRepository extends JpaRepository<SalesRecordBean, String> {
    List<SalesRecordBean> findByProductIdAndSaleDateBetween(String productId, LocalDate start, LocalDate end);
    List<SalesRecordBean> findByProductId(String productId);
}
