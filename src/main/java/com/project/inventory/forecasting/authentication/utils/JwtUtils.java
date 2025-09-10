package com.project.inventory.forecasting.authentication.utils;

import com.project.inventory.forecasting.authentication.models.UserBean;
import com.project.inventory.forecasting.common.configs.InventoryConfig;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtils {
    private static final Logger LOG = LoggerFactory.getLogger(JwtUtils.class);

	@Autowired
	private InventoryConfig inventoryConfig;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(inventoryConfig.getJwtSecret().getBytes());
    }

    public String generateToken(UserBean userBean) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", userBean.getRole().name());
        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject(userBean.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + inventoryConfig.getJwtExpiryTime()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
        LOG.info("Generated JWT for user: {}", userBean.getUsername());
        return token;
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

	public long getExpirationMillis(String token) {
        return Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
                .parseClaimsJws(token).getBody().getExpiration().getTime();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            LOG.info("JWT validated successfully");
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            LOG.error("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }
}
