package com.manhhiepxyz.englishlearning.dto.flashcard.response;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record FlashcardTopicDto(
        Long id,
        String name,
        String description,
        EnglishLevel level,
        long totalCards,
        long dueCards,
        long masteredCards,
        boolean isSystem,
        boolean isSubscribed,
        LocalDateTime createdAt) {
}
