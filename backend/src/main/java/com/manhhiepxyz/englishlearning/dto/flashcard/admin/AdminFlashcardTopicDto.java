package com.manhhiepxyz.englishlearning.dto.flashcard.admin;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AdminFlashcardTopicDto {
    private Long id;
    private String name;
    private String description;
    private EnglishLevel level;
    private Boolean isActive;
    private long cardCount;
    private long subscriberCount;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
