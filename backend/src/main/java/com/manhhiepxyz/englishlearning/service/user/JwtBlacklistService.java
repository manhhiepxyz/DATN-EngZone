package com.manhhiepxyz.englishlearning.service.user;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.manhhiepxyz.englishlearning.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtBlacklistService {
    
    private final JwtUtil jwtUtil;
    
    // In-memory blacklist cache
    private final Cache<String, String> blacklistCache = Caffeine.newBuilder()
            .expireAfterWrite(24, TimeUnit.HOURS) // Cấu hình đủ dài để phủ các token
            .build();
    
    public void blacklistToken(String token) {
        try {
            Date expiration = jwtUtil.getExpirationDateFromToken(token);
            long currentTime = System.currentTimeMillis();
            long ttlMillis = expiration.getTime() - currentTime;
            
            if (ttlMillis > 0) {
                String blacklistKey = buildBlacklistKey(token);
                // Vì Caffeine không hỗ trợ set TTL linh động trên từng entry qua API đơn giản,
                // ta sẽ đặt TTL cố định chung hoặc cứ lưu nó lại, vì token đã hết hạn sẽ ko pass token checks anyway.
                blacklistCache.put(blacklistKey, "revoked");
                
                String username = jwtUtil.getUsernameFromToken(token);
                log.info("Token blacklisted successfully for user: {} (TTL: {} ms)", username, ttlMillis);
            } else {
                log.warn("Token is already expired, no need to blacklist");
            }
        } catch (Exception e) {
            log.error("Error blacklisting token: {}", e.getMessage());
            throw new RuntimeException("Failed to blacklist token");
        }
    }
    
    public boolean isTokenBlacklisted(String token) {
        try {
            String blacklistKey = buildBlacklistKey(token); 
            boolean isBlacklisted = blacklistCache.getIfPresent(blacklistKey) != null;
            
            if (isBlacklisted) {
                log.debug("Token is blacklisted");
            }
            
            return isBlacklisted;
        } catch (Exception e) {
            log.error("Error checking token blacklist status: {}", e.getMessage());
            return false;
        }
    }
    
    private String buildBlacklistKey(String token) {
        String tokenHash = jwtUtil.hashToken(token);
        return "blacklist:" + tokenHash; 
    }
    
    public void blacklistAllUserTokens(String username) {
        log.info("blacklistAllUserTokens called for user: {}", username);
        log.warn("Full implementation requires tracking all user tokens");
    }
    
    public long getBlacklistedTokenCount() {
        return blacklistCache.estimatedSize();
    }
}
