package com.project.inventory.forecasting.authentication.services;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JwtBlacklistService {
    private static final Logger LOG = LoggerFactory.getLogger(JwtBlacklistService.class);
    // Map<token, expiryTimeMillis>
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    public void blacklistToken(String token, long expiryTimeMillis) {
        LOG.info("Blacklisting token until {}", expiryTimeMillis);
        blacklist.put(token, expiryTimeMillis);
    }

    public boolean isTokenBlacklisted(String token) {
        Long expiry = blacklist.get(token);
        if (expiry == null) return false;
        if (System.currentTimeMillis() > expiry) {
            LOG.info("Token expired and removed from blacklist");
            blacklist.remove(token);
            return false;
        }
        LOG.info("Token is blacklisted");
        return true;
    }
}
