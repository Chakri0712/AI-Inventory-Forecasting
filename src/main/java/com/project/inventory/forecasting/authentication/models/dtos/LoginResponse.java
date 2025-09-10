package com.project.inventory.forecasting.authentication.models.dtos;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.project.inventory.forecasting.authentication.enums.UserRole;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Generated;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Generated
@Data
@ToString
@SuperBuilder
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class LoginResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private String token;
    private String username;

	@Enumerated(EnumType.STRING)
    private UserRole role;

	private String error;

}
