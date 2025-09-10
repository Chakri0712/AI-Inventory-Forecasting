package com.project.inventory.forecasting.authentication.models.dtos;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.project.inventory.forecasting.authentication.enums.UserRole;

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
public class RegisterRequest implements Serializable {

	private static final long serialVersionUID = 3L;
	private String username;
    private String password;
	private String email;
	private UserRole role;

}
