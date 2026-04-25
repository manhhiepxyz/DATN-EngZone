package com.manhhiepxyz.englishlearning.service.user;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.manhhiepxyz.englishlearning.dto.user.OtpData;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.OtpType;
import com.manhhiepxyz.englishlearning.exception.*;
import com.manhhiepxyz.englishlearning.exception.*;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisOtpService {
    
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MAX_OTP_ATTEMPTS = 3;
    private static final int RATE_LIMIT_MAX = 5;
    private static final int RATE_LIMIT_WINDOW_HOURS = 1;
    
    // In-memory cache thay cho Redis
    private final Cache<String, OtpData> otpCache = Caffeine.newBuilder()
            .expireAfterWrite(OTP_EXPIRY_MINUTES, TimeUnit.MINUTES)
            .build();
            
    private final Cache<String, Integer> rateLimitCache = Caffeine.newBuilder()
            .expireAfterWrite(RATE_LIMIT_WINDOW_HOURS, TimeUnit.HOURS)
            .build();
    
    public void generateAndSendOtp(String email, OtpType otpType, String ipAddress) {
        if (isRateLimited(email, otpType)) {
            throw new RateLimitExceededException(
                "Bạn đã vượt quá giới hạn " + RATE_LIMIT_MAX + " OTP trong " + RATE_LIMIT_WINDOW_HOURS + " giờ. Vui lòng thử lại sau."
            );
        }
        
        String otp = generateSecureOtp();
        String otpKey = buildOtpKey(email, otpType);
        
        OtpData otpData = new OtpData(otp, ipAddress);
        
        try {
            otpCache.put(otpKey, otpData);
        } catch (Exception e) {
            log.error("Failed to store OTP in cache for email: {}", email, e);
            throw new RuntimeException("Không thể tạo mã OTP. Vui lòng thử lại sau.");
        }
        
        updateRateLimit(email, otpType);
        
        try {
            emailService.sendOtp(email, otp, otpType);
        } catch (Exception e) {
            otpCache.invalidate(otpKey);
            log.error("Failed to send OTP email to: {}", email, e);
            throw new EmailSendFailedException("Không thể gửi email OTP. Vui lòng kiểm tra lại địa chỉ email.");
        }
        
        log.info("OTP sent successfully to email: {} for type: {} from IP: {}", email, otpType, ipAddress);
    }
    
    public boolean verifyOtp(String email, String inputOtp, OtpType otpType) {
        String otpKey = buildOtpKey(email, otpType);
        
        OtpData storedOtp = otpCache.getIfPresent(otpKey);
        
        if (storedOtp == null) {
            log.warn("OTP verification failed - OTP not found or expired for email: {}", email);
            throw new OtpExpiredException("Mã OTP không tồn tại hoặc đã hết hạn. Vui lòng yêu cầu mã mới.");
        }
        
        if (storedOtp.hasMaxAttempts()) {
            otpCache.invalidate(otpKey);
            log.warn("OTP verification failed - Max attempts reached for email: {}", email);
            throw new OtpMaxAttemptsException("Đã vượt quá " + MAX_OTP_ATTEMPTS + " lần thử sai. Vui lòng tạo mã OTP mới.");
        }
        
        if (!storedOtp.getOtp().equals(inputOtp)) {
            storedOtp.incrementAttempts();
            int remainingAttempts = MAX_OTP_ATTEMPTS - storedOtp.getAttempts();
            
            otpCache.put(otpKey, storedOtp);
            
            log.warn("OTP verification failed - Invalid OTP for email: {} (attempt: {})", 
                    email, storedOtp.getAttempts());
            
            throw new OtpInvalidException("Mã OTP không chính xác. Còn lại " + remainingAttempts + " lần thử.");
        }
        
        otpCache.invalidate(otpKey);
        
        if (otpType == OtpType.VERIFY_EMAIL) {
            activateUserAccount(email);
        }
        
        log.info("OTP verification successful for email: {} type: {}", email, otpType);
        return true;
    }
    
    private boolean isRateLimited(String email, OtpType otpType) {
        String rateLimitKey = buildRateLimitKey(email, otpType);
        Integer count = rateLimitCache.getIfPresent(rateLimitKey);
        return count != null && count >= RATE_LIMIT_MAX;
    }
    
    private void updateRateLimit(String email, OtpType otpType) {
        String rateLimitKey = buildRateLimitKey(email, otpType);
        rateLimitCache.asMap().compute(rateLimitKey, (k, v) -> (v == null) ? 1 : v + 1);
    }
    
    private String generateSecureOtp() {
        return String.format("%06d", secureRandom.nextInt(1000000));
    }
    
    private String buildOtpKey(String email, OtpType otpType) {
        return "otp:" + otpType.name() + ":" + email.toLowerCase();
    }
    
    private String buildRateLimitKey(String email, OtpType otpType) {
        return "rate_limit:" + otpType.name() + ":" + email.toLowerCase();
    }
    
    private void activateUserAccount(String email) {
        try {
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setIsActive(true);
                user.setIsVerified(true);
                userRepository.save(user);
                log.info("User account activated for email: {}", email);
            } else {
                log.error("User not found for email: {} during account activation", email);
                throw new UserNotFoundException("Không tìm thấy tài khoản để kích hoạt");
            }
        } catch (Exception e) {
            log.error("Error activating user account for email: {}", email, e);
            throw new RuntimeException("Không thể kích hoạt tài khoản. Vui lòng liên hệ hỗ trợ.");
        }
    }
    
    public OtpInfo getOtpInfo(String email, OtpType otpType) {
        String otpKey = buildOtpKey(email, otpType);
        String rateLimitKey = buildRateLimitKey(email, otpType);
        
        boolean exists = otpCache.getIfPresent(otpKey) != null;
        Long ttl = exists ? (long) OTP_EXPIRY_MINUTES * 60 : null; // Giả lập TTL vì Caffeine ko hỗ trợ lấy TTL trực tiếp dễ dàng
        
        Integer countObj = rateLimitCache.getIfPresent(rateLimitKey);
        int rateLimitCount = countObj != null ? countObj : 0;
        
        return new OtpInfo(exists, ttl, rateLimitCount, RATE_LIMIT_MAX - rateLimitCount);
    }
    
    public static class OtpInfo {
        private final boolean exists;
        private final Long ttlSeconds;
        private final int rateLimitUsed;
        private final int rateLimitRemaining;
        
        public OtpInfo(boolean exists, Long ttlSeconds, int rateLimitUsed, int rateLimitRemaining) {
            this.exists = exists;
            this.ttlSeconds = ttlSeconds;
            this.rateLimitUsed = rateLimitUsed;
            this.rateLimitRemaining = rateLimitRemaining;
        }
        
        // Getters
        public boolean isExists() { return exists; }
        public Long getTtlSeconds() { return ttlSeconds; }
        public int getRateLimitUsed() { return rateLimitUsed; }
        public int getRateLimitRemaining() { return rateLimitRemaining; }
    }
}
