package com.project.inventory.forecasting.auditing.services;

import com.project.inventory.forecasting.auditing.models.LogsBean;
import com.project.inventory.forecasting.auditing.repositories.LogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogService {

    @Autowired
    private LogRepository logRepository;

	/**
     * Build and save a log entry in one call.
     * This method is transactional and ensures that logs are persisted reliably.
     * @param userId the user ID associated with the event (nullable)
     * @param eventType the type of event (e.g., USER_REGISTERED, PRODUCT_CREATED)
     * @param endpoint the API endpoint or service method where the event occurred
     * @param details a meaningful description of the event
     * @return the persisted LogsBean entity
     */
    @Transactional
    public LogsBean createAndSaveLog(String userId, String eventType, String endpoint, String details) {
        LogsBean logsBean = LogsBean.builder()
                .timestamp(java.time.LocalDateTime.now())
                .userId(userId)
                .eventType(eventType)
                .endpoint(endpoint)
                .details(details)
                .correlationId(java.util.UUID.randomUUID().toString())
                .build();
        return logRepository.save(logsBean);
    }
}
