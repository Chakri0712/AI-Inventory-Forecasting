package com.project.inventory.forecasting.auditing.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

import com.project.inventory.forecasting.common.models.AbstractBean;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "logs")
@NoArgsConstructor
@SuperBuilder
public class LogsBean extends AbstractBean {

	private static final long serialVersionUID = 1L;
    private LocalDateTime timestamp;
    private String userId;
    private String eventType;
    private String endpoint;
    @Column(length = 2000)
    private String details;
    private String correlationId;

}

