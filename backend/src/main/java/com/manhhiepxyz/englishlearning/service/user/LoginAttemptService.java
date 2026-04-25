package com.manhhiepxyz.englishlearning.service.user;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Service quản lý login attempts và account lockout
 * Chặn tài khoản sau 5 lần đăng nhập sai trong 15 phút
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoginAttemptService {
    
    // Cấu hình
    private static final int MAX_ATTEMPTS = 5;
    private static final int ATTEMPT_WINDOW_MINUTES = 15;
    private static final int BLOCK_DURATION_MINUTES = 15;
    
    // Sử dụng Caffeine Cache thay cho Redis
    private final Cache<String, Integer> attemptsCache = Caffeine.newBuilder()
            .expireAfterWrite(ATTEMPT_WINDOW_MINUTES, TimeUnit.MINUTES)
            .build();
            
    private final Cache<String, Long> blockCache = Caffeine.newBuilder()
            .expireAfterWrite(BLOCK_DURATION_MINUTES, TimeUnit.MINUTES)
            .build();
            
    public void loginFailed(String usernameOrEmail) {
        String key = usernameOrEmail.toLowerCase();
        
        Integer attempts = attemptsCache.asMap().compute(key, (k, v) -> (v == null) ? 1 : v + 1);
        
        if (attempts >= MAX_ATTEMPTS) {
            blockAccount(key);
            log.warn("Account blocked due to too many failed login attempts: {}", usernameOrEmail);
        } else {
            log.info("Login failed for: {} - Attempt {}/{}", usernameOrEmail, attempts, MAX_ATTEMPTS);
        }
    }
    
    public void loginSucceeded(String usernameOrEmail) {
        String key = usernameOrEmail.toLowerCase();
        attemptsCache.invalidate(key);
        blockCache.invalidate(key);
        log.debug("Login attempts cleared for: {}", usernameOrEmail);
    }
    
    public boolean isBlocked(String usernameOrEmail) {
        String key = usernameOrEmail.toLowerCase();
        Long blockTime = blockCache.getIfPresent(key);
        if (blockTime != null) {
            long remaining = blockTime - System.currentTimeMillis();
            if (remaining > 0) {
                log.debug("Account {} is blocked for {} more minutes", usernameOrEmail, TimeUnit.MILLISECONDS.toMinutes(remaining));
                return true;
            } else {
                blockCache.invalidate(key);
            }
        }
        return false;
    }
    
    public int getRemainingAttempts(String usernameOrEmail) {
        String key = usernameOrEmail.toLowerCase();
        Integer attempts = attemptsCache.getIfPresent(key);
        if (attempts == null) {
            return MAX_ATTEMPTS;
        }
        return Math.max(0, MAX_ATTEMPTS - attempts);
    }
    
    public Long getBlockTimeRemaining(String usernameOrEmail) {
        String key = usernameOrEmail.toLowerCase();
        Long blockTime = blockCache.getIfPresent(key);
        if (blockTime == null) return null;
        long diffMs = blockTime - System.currentTimeMillis();
        return diffMs > 0 ? TimeUnit.MILLISECONDS.toMinutes(diffMs) : null;
    }
    
    private void blockAccount(String key) {
        long blockUntil = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(BLOCK_DURATION_MINUTES);
        blockCache.put(key, blockUntil);
    }
    
    public void unblockAccount(String usernameOrEmail) {
        String key = usernameOrEmail.toLowerCase();
        attemptsCache.invalidate(key);
        blockCache.invalidate(key);
        log.info("Account manually unblocked: {}", usernameOrEmail);
    }
    
    public LoginAttemptStats getStats(String usernameOrEmail) {
        int remainingAttempts = getRemainingAttempts(usernameOrEmail);
        boolean isBlocked = isBlocked(usernameOrEmail);
        Long blockTimeRemaining = isBlocked ? getBlockTimeRemaining(usernameOrEmail) : null;
        
        return new LoginAttemptStats(usernameOrEmail, remainingAttempts, isBlocked, blockTimeRemaining);
    }
    
    public static class LoginAttemptStats {
        private final String identifier;
        private final int remainingAttempts;
        private final boolean blocked;
        private final Long blockTimeRemainingMinutes;
        
        public LoginAttemptStats(String identifier, int remainingAttempts, boolean blocked, Long blockTimeRemainingMinutes) {
            this.identifier = identifier;
            this.remainingAttempts = remainingAttempts;
            this.blocked = blocked;
            this.blockTimeRemainingMinutes = blockTimeRemainingMinutes;
        }
        
        public String getIdentifier() { return identifier; }
        public int getRemainingAttempts() { return remainingAttempts; }
        public boolean isBlocked() { return blocked; }
        public Long getBlockTimeRemainingMinutes() { return blockTimeRemainingMinutes; }
    }
}
