package com.manhhiepxyz.englishlearning.dto.user.response;

import com.manhhiepxyz.englishlearning.enums.AccountTier;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Complete user information including stats and activity
 * Used for profile page and detailed user views
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "ThÃ´ng tin chi tiáº¿t ngÆ°á»i dÃ¹ng (bao gá»“m stats vÃ  activity)")
public class UserDetailDto {

    // ==================== BASIC USER INFO ====================

    @Schema(description = "ID ngÆ°á»i dÃ¹ng", example = "1")
    private Long id;

    @Schema(description = "TÃªn Ä‘Äƒng nháº­p", example = "john_doe")
    private String username;

    @Schema(description = "Email", example = "john@example.com")
    private String email;

    @Schema(description = "Há» vÃ  tÃªn", example = "John Doe")
    private String fullName;

    @Schema(description = "URL há» Ä‘Ã i diá»‡n (nÃªu cÃ³)", example = "https://example.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "Vai trÃ²", example = "USER")
private UserRole role;

    @Schema(description = "TAÂAÂi khoAÂAÂn A,Â?~ang hoAÂAÂt A,Â?~AÂAÂ,Âng", example = "true")
    private Boolean isActive;

    @Schema(description = "Email Ä‘Ã£ xÃ¡c thá»±c", example = "true")
    private Boolean isVerified;

    @Schema(description = "Hang tai khoan", example = "FREE")
    private AccountTier accountTier;

    @Schema(description = "Ngay het han premium")
    private LocalDateTime premiumExpireDate;

    @Schema(description = "Trình độ tự chọn cho gợi ý lộ trình (A1–C2)")
    private EnglishLevel englishLevel;

    @Schema(description = "Thá»i Ä‘iá»ƒm táº¡o tÃ i khoáº£n")
    private LocalDateTime createdAt;

    @Schema(description = "Thá»i Ä‘iá»ƒm cáº­p nháº­t")
    private LocalDateTime updatedAt;

    // ==================== STATS (Embedded) ====================

    @Schema(description = "Thá»‘ng kÃª ngÆ°á»i dÃ¹ng")
    private UserStatsDto stats;

    // ==================== ACTIVITY (Embedded) ====================

    @Schema(description = "Hoáº¡t Ä‘á»™ng ngÆ°á»i dÃ¹ng")
    private UserActivityDto activity;

    // ==================== CONVENIENCE GETTERS ====================
    // For backward compatibility with old frontend code

    @Schema(description = "Tá»•ng Ä‘iá»ƒm (shortcut)", example = "1500")
    public Integer getTotalPoints() {
        return stats != null ? stats.getTotalPoints() : 0;
    }

    @Schema(description = "Streak hiá»‡n táº¡i (shortcut)", example = "7")
    public Integer getStreakDays() {
        return stats != null ? stats.getCurrentStreak() : 0;
    }

    @Schema(description = "NgÃ y Ä‘Äƒng nháº­p cuá»‘i (shortcut)")
    public LocalDateTime getLastLoginDate() {
        return activity != null ? activity.getLastLoginDate() : null;
    }

    // ==================== HELPER METHODS ====================

    /**
     * Check if user is admin
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    /**
     * Check if user is teacher
     */
    public boolean isTeacher() {
        return role == UserRole.TEACHER;
    }

    /**
     * Check if user is student
     */
    public boolean isStudent() {
        return role == UserRole.USER;
    }

    /**
     * Get display name (fullName or username)
     */
    public String getDisplayName() {
        return (fullName != null && !fullName.isEmpty()) ? fullName : username;
    }
}
