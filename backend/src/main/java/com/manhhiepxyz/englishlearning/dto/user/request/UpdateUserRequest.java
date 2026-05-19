package com.manhhiepxyz.englishlearning.dto.user.request;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {
    @Size(max = 100)
    private String fullName;
    
    @Size(max = 500)
    private String avatarUrl;

    /** Trình độ tự khai báo — dùng cho gợi ý lộ trình (AI Advisor). */
    private EnglishLevel englishLevel;
}
