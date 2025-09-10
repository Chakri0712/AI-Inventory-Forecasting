package com.project.inventory.forecasting.authentication.models;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import com.project.inventory.forecasting.authentication.enums.UserRole;
import com.project.inventory.forecasting.common.models.AbstractBean;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@SuperBuilder
public class UserBean extends AbstractBean {

	private static final long serialVersionUID = 1L;
    private String username;
    private String email;
    private String password;
    @Enumerated(EnumType.STRING)
    private UserRole role;

}

