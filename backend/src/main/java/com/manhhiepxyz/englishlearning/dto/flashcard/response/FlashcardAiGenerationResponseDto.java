package com.manhhiepxyz.englishlearning.dto.flashcard.response;

import lombok.Builder;

import java.util.List;

@Builder
public record FlashcardAiGenerationResponseDto(
        FlashcardTopicDto topic,
        int requestedCount,
        int generatedCount,
        int skippedCount,
        List<FlashcardReviewItemDto> items) {
}
