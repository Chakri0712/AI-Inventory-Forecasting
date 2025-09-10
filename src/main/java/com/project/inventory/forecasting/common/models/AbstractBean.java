package com.project.inventory.forecasting.common.models;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.UUID;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Generated;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Generated
@MappedSuperclass
@Data
@ToString
@EqualsAndHashCode(exclude = {"created", "updated"}, callSuper = false)
@SuperBuilder
@NoArgsConstructor
public abstract class AbstractBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@Builder.Default
	private String id = UUID.randomUUID().toString();

	private ZonedDateTime created;

	private ZonedDateTime updated;

	@PrePersist
	protected void onCreate() {
		ZonedDateTime now = ZonedDateTime.now();
		this.updated = now;
		this.created = now;
	}

	@PreUpdate
	protected void onUpdate() {
		this.updated = ZonedDateTime.now();
	}
}
