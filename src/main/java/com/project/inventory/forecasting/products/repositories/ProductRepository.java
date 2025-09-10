package com.project.inventory.forecasting.products.repositories;

import com.project.inventory.forecasting.products.models.ProductBean;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<ProductBean, String> {
}

