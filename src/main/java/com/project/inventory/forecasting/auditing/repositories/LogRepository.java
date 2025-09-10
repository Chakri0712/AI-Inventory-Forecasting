package com.project.inventory.forecasting.auditing.repositories;

import com.project.inventory.forecasting.auditing.models.LogsBean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogRepository extends JpaRepository<LogsBean, Long> {
}

