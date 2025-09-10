package com.project.inventory.forecasting.authentication.repositories;

import com.project.inventory.forecasting.authentication.models.UserBean;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserBean, String> {
    Optional<UserBean> findByUsername(String username);
    Optional<UserBean> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}

