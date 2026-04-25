package com.manhhiepxyz.englishlearning.dto.flashcard.response;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record FlashcardDueResponseDto(
        boolean hasCards,
        String message,
        int dueCount,
        LocalDateTime nextReviewAt,
        List<FlashcardReviewItemDto> cards) {
}
