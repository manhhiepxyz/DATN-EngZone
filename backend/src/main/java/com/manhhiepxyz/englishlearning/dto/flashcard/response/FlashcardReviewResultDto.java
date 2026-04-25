package com.manhhiepxyz.englishlearning.dto.flashcard.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record FlashcardReviewResultDto(
        Long notebookItemId,
        Integer memoryLevel,
        Integer repetition,
        Integer intervalDays,
        Double easeFactor,
        LocalDateTime nextReviewDate,
        boolean shouldRepeatInSession,
        String message) {
}
