package com.project.inventory.forecasting.authentication.utils;

import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.common.configs.InventoryConfig;
import com.project.inventory.forecasting.authentication.enums.UserRole;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class JwtUtilsTest {
    @Mock
    private InventoryConfig inventoryConfig;

    @InjectMocks
    private JwtUtils jwtUtils;

    private UserBean userBean;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userBean = new UserBean();
        userBean.setUsername("testuser");
        userBean.setPassword("password");
        userBean.setRole(UserRole.ADMIN);
        when(inventoryConfig.getJwtSecret()).thenReturn("mysecretkeymysecretkeymysecretkeymysecretkey");
        when(inventoryConfig.getJwtExpiryTime()).thenReturn(60000); // 1 minute
    }

    @Test
    void testGenerateAndValidateToken() {
        String token = jwtUtils.generateToken(userBean);
        assertNotNull(token);
        assertTrue(jwtUtils.validateToken(token));
        assertEquals("testuser", jwtUtils.getUsernameFromToken(token));
        assertTrue(jwtUtils.getExpirationMillis(token) > new Date().getTime());
    }

    @Test
    void testValidateToken_invalid() {
        assertFalse(jwtUtils.validateToken("invalid.token.value"));
    }
}
