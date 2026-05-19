package com.manhhiepxyz.englishlearning.service.user;

import com.manhhiepxyz.englishlearning.dto.user.request.ChangePasswordRequest;
import com.manhhiepxyz.englishlearning.dto.user.request.UpdateUserRequest;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.entity.user.UserActivity;
import com.manhhiepxyz.englishlearning.entity.user.UserStats;
import com.manhhiepxyz.englishlearning.enums.AccountTier;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.exception.InvalidCredentialsException;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.grammar.UserGrammarProgressRepository;
import com.manhhiepxyz.englishlearning.repository.listening.UserListeningProgressRepository;
import com.manhhiepxyz.englishlearning.repository.reading.UserReadingProgressRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserActivityRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserLearningBehaviorRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserStatsRepository;
import com.manhhiepxyz.englishlearning.util.ValidationUtil;
import com.manhhiepxyz.englishlearning.dto.user.response.LeaderboardResponse;
import com.manhhiepxyz.englishlearning.dto.user.response.UserLeaderboardDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserService {

    private static final String UPPERCASE = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SPECIALS = "@#!";
    private static final String ALL_PASSWORD_CHARS = UPPERCASE + LOWERCASE + DIGITS + SPECIALS;
    private static final int GENERATED_PASSWORD_LENGTH = 12;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final UserStatsRepository statsRepository;
    private final UserActivityRepository activityRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final UserGrammarProgressRepository grammarProgressRepository;
    private final UserReadingProgressRepository readingProgressRepository;
    private final UserListeningProgressRepository listeningProgressRepository;
    private final UserLearningBehaviorRepository learningBehaviorRepository;

    // ==================== BASIC CRUD ====================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByIdWithSyncedLevel(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User updateUser(Long id, UpdateUserRequest updateUserRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));
        if (updateUserRequest.getFullName() != null) {
            user.setFullName(updateUserRequest.getFullName());
        }
        if (updateUserRequest.getAvatarUrl() != null) {
            user.setAvatarUrl(updateUserRequest.getAvatarUrl());
        }
        if (updateUserRequest.getEnglishLevel() != null) {
            user.setEnglishLevel(updateUserRequest.getEnglishLevel());
        }
        return userRepository.save(user);
    }

    /**
     * Cập nhật trình độ tự chọn — chỉ ảnh hưởng pool gợi ý AI Advisor, không khóa lộ trình học.
     */
    public User updateLearningLevel(Long id, EnglishLevel englishLevel) {
        if (englishLevel == null) {
            throw new IllegalArgumentException("Trình độ không hợp lệ");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));
        user.setEnglishLevel(englishLevel);
        log.info("User {} set learning level for recommendations: {}", id, englishLevel);
        return userRepository.save(user);
    }

    // ==================== AUTHENTICATION & SECURITY ====================

    /**
     * ✅ ENHANCED: Delete user with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 200, multiplier = 1.5))
    public User deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        String username = user.getUsername();
        log.info("Starting deletion of user: {}", username);

        try {
            // 1. Xóa User Progress
            grammarProgressRepository.deleteByUserId(id);
            readingProgressRepository.deleteByUserId(id);
            listeningProgressRepository.deleteByUserId(id);

            // 2. Xóa Learning Behavior
            learningBehaviorRepository.findById(id).ifPresent(
                    behavior -> learningBehaviorRepository.delete(behavior));

            // 3. Xóa Activity (invalidate tokens trước)
            activityRepository.findById(id).ifPresent(activity -> {
                activity.invalidateAllTokens();
                activityRepository.save(activity);
                activityRepository.delete(activity);
            });

            // 4. Xóa Stats
            statsRepository.findById(id).ifPresent(
                    stats -> statsRepository.delete(stats));

            // 5. Xóa User
            userRepository.delete(user);

            log.info("✅ Successfully deleted user: {}", username);
        } catch (Exception e) {
            log.error("❌ Failed to delete user: {}", username, e);
            throw new RuntimeException("Không thể xóa người dùng: " + e.getMessage());
        }

        return user;
    }

    /**
     * ✅ ENHANCED: Change password with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 200, multiplier = 1.5))
    public void changePassword(Long userId, ChangePasswordRequest changePasswordRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        if (!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmPassword())) {
            throw new InvalidCredentialsException("Mật khẩu xác nhận không khớp");
        }

        if (!passwordEncoder.matches(changePasswordRequest.getOldPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Mật khẩu cũ không chính xác");
        }

        if (changePasswordRequest.getOldPassword().equals(changePasswordRequest.getNewPassword())) {
            throw new InvalidCredentialsException("Mật khẩu mới phải khác mật khẩu cũ");
        }

        ValidationUtil.validatePassword(changePasswordRequest.getNewPassword());

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userRepository.save(user);

        UserActivity activity = activityRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User activity not found"));

        activity.invalidateAllTokens();
        activityRepository.save(activity);

        log.info("Password changed successfully for user ID: {} (all tokens invalidated)", userId);
    }

    /**
     * ✅ ENHANCED: Block user with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 200, multiplier = 1.5))
    public void blockUser(long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        user.setIsActive(false);
        userRepository.save(user);

        UserActivity activity = activityRepository.findById(id).orElse(null);
        if (activity != null) {
            activity.invalidateAllTokens();
            activityRepository.save(activity);
        }

        log.info("User {} has been BLOCKED and all sessions INVALIDATED", user.getUsername());
    }

    public void unblockUser(long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        user.setIsActive(true);
        userRepository.save(user);

        log.info("User {} has been UNBLOCKED", user.getUsername());
    }

    public void resetPasswordByAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));

        String newPassword = generateRandomPassword();
        ValidationUtil.validatePassword(newPassword);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        UserActivity activity = activityRepository.findById(userId).orElse(null);
        if (activity != null) {
            activity.invalidateAllTokens();
            activityRepository.save(activity);
        }

        emailService.sendAdminResetPasswordEmail(user.getEmail(), user.getUsername(), newPassword);
        log.info("Admin reset password successfully for user {}", user.getUsername());
    }

    /**
     * ✅ ENHANCED: Update last login with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 1.5))
    public void updateLastLogin(Long id, String ip, String userAgent) {
        UserActivity activity = activityRepository.findById(id)
                .orElseGet(() -> createNewActivity(id));

        activity.recordLogin(ip != null ? ip : "unknown", userAgent != null ? userAgent : "unknown");
        activityRepository.save(activity);

        log.debug("Last login updated for user ID: {}", id);
    }

    @Deprecated
    public void updateLastLogin(Long id) {
        updateLastLogin(id, null, null);
    }

    private String generateRandomPassword() {
        StringBuilder password = new StringBuilder(GENERATED_PASSWORD_LENGTH);
        password.append(randomChar(UPPERCASE));
        password.append(randomChar(LOWERCASE));
        password.append(randomChar(DIGITS));
        password.append(randomChar(SPECIALS));

        for (int i = password.length(); i < GENERATED_PASSWORD_LENGTH; i++) {
            password.append(randomChar(ALL_PASSWORD_CHARS));
        }

        return shuffle(password.toString());
    }

    private char randomChar(String source) {
        return source.charAt(SECURE_RANDOM.nextInt(source.length()));
    }

    private String shuffle(String input) {
        char[] chars = input.toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = SECURE_RANDOM.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }

    // ==================== GAMIFICATION ====================

    /**
     * ✅ ENHANCED: Add points with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 1.5))
    public void addPoints(Long userId, int points) {
        UserStats stats = statsRepository.findById(userId)
                .orElseGet(() -> createNewStats(userId));

        stats.addPoints(points);
        statsRepository.save(stats);

        log.debug("Added {} points to user ID: {} (Total: {})",
                points, userId, stats.getTotalPoints());
    }

    /**
     * ✅ ENHANCED: Update streak with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 1.5))
    public void updateStreakDays(Long userId, int streakDays) {
        UserStats stats = statsRepository.findById(userId)
                .orElseGet(() -> createNewStats(userId));

        stats.setCurrentStreak(streakDays);
        statsRepository.save(stats);

        log.debug("Updated streak to {} days for user ID: {}", streakDays, userId);
    }

    /**
     * ✅ ENHANCED: Increment lesson with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 1.5))
    public void incrementLessonCompleted(Long userId, ParentType parentType) {
        UserStats stats = statsRepository.findById(userId)
                .orElseGet(() -> createNewStats(userId));

        stats.incrementLessons(parentType);
        statsRepository.save(stats);

        log.debug("Incremented {} lesson for user ID: {}", parentType, userId);
    }

    /**
     * ✅ ENHANCED: Add study time with retry on optimistic lock
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 1.5))
    public void addStudyTime(Long userId, int minutes) {
        UserStats stats = statsRepository.findById(userId)
                .orElseGet(() -> createNewStats(userId));

        stats.addStudyTime(minutes);
        statsRepository.save(stats);

        log.debug("Added {} minutes study time for user ID: {}", minutes, userId);
    }

    // ==================== QUERIES ====================

    public List<UserStats> getTopUsersByPoints(int minPoints) {
        return statsRepository.findTopByPoints(minPoints,
                org.springframework.data.domain.PageRequest.of(0, 10));
    }

    public LeaderboardResponse getLeaderboard() {
        // Lấy top 50 user (sử dụng findTopByPoints với page 0, size 50)
        List<UserStats> topStats = statsRepository.findTopByPoints(0, org.springframework.data.domain.PageRequest.of(0, 50));
        
        List<UserLeaderboardDto> topUsers = new java.util.ArrayList<>();
        long currentRank = 1;
        for (UserStats stats : topStats) {
            String fullName = stats.getUser() != null ? stats.getUser().getFullName() : "Unknown";
            String avatarUrl = stats.getUser() != null ? stats.getUser().getAvatarUrl() : null;
            String username = stats.getUser() != null ? stats.getUser().getUsername() : "Unknown";
            
            topUsers.add(UserLeaderboardDto.builder()
                    .rank(currentRank++)
                    .userId(stats.getUserId())
                    .username(username)
                    .fullName(fullName)
                    .avatarUrl(avatarUrl)
                    .totalPoints(stats.getTotalPoints())
                    .build());
        }

        // Lấy thông tin user hiện tại
        User currentUser = getCurrentUser();
        UserStats currentUserStats = statsRepository.findById(currentUser.getId()).orElseGet(() -> createNewStats(currentUser.getId()));
        Long userRank = statsRepository.getUserRankByPoints(currentUser.getId());
        
        UserLeaderboardDto currentUserRankDto = UserLeaderboardDto.builder()
                .rank(userRank != null ? userRank : topStats.size() + 1)
                .userId(currentUser.getId())
                .username(currentUser.getUsername())
                .fullName(currentUser.getFullName())
                .avatarUrl(currentUser.getAvatarUrl())
                .totalPoints(currentUserStats.getTotalPoints())
                .build();
                
        return LeaderboardResponse.builder()
                .topUsers(topUsers)
                .currentUserRank(currentUserRankDto)
                .build();
    }

    public List<UserStats> getTopUsersByStreakDays(int minStreakDays) {
        return statsRepository.findTopByStreak(minStreakDays,
                org.springframework.data.domain.PageRequest.of(0, 10));
    }

    public List<User> getActiveUsers() {
        return userRepository.findByIsActiveTrue();
    }

    public List<User> getUsersByAccountTier(AccountTier tier) {
        return userRepository.findByAccountTier(tier);
    }

    public User extendPremium(Long userId, int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("days must be greater than 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentExpiry = user.getPremiumExpireDate();
        LocalDateTime premiumStart = currentExpiry != null && currentExpiry.isAfter(now) ? currentExpiry : now;

        user.setAccountTier(AccountTier.PREMIUM);
        user.setPremiumExpireDate(premiumStart.plusDays(days));
        return userRepository.save(user);
    }

    public User cancelPremium(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setAccountTier(AccountTier.FREE);
        user.setPremiumExpireDate(null);
        return userRepository.save(user);
    }

    // ==================== HELPER METHODS ====================

    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private UserStats createNewStats(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserStats stats = UserStats.builder()
                .userId(userId)
                .user(user)
                .totalPoints(0)
                .currentStreak(0)
                .longestStreak(0)
                .totalLessonsCompleted(0)
                .grammarCompleted(0)
                .readingCompleted(0)
                .listeningCompleted(0)
                .totalStudyTimeMinutes(0)
                .build();

        log.warn("Creating missing stats for user ID: {}", userId);
        return statsRepository.save(stats);
    }

    private UserActivity createNewActivity(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserActivity activity = UserActivity.builder()
                .userId(userId)
                .user(user)
                .loginCount(0)
                .build();

        log.warn("Creating missing activity for user ID: {}", userId);
        return activityRepository.save(activity);
    }

    public UserStats getUserStats(Long userId) {
        return statsRepository.findById(userId)
                .orElseGet(() -> createNewStats(userId));
    }

    public UserActivity getUserActivity(Long userId) {
        return activityRepository.findById(userId)
                .orElseGet(() -> createNewActivity(userId));
    }
}
