package com.project.inventory.forecasting.orders.repositories;

import com.project.inventory.forecasting.orders.models.PurchaseOrderBean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrderBean, String> {
    List<PurchaseOrderBean> findByProductId(String productId);
}
