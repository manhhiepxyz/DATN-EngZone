package com.manhhiepxyz.englishlearning.dto.flashcard.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record FlashcardReviewItemDto(
        Long notebookItemId,
        Long topicId,
        String topicName,
        String englishWord,
        String vietnameseMeaning,
        String pronunciation,
        String exampleSentence,
        Boolean isStarred,
        Integer memoryLevel,
        LocalDateTime nextReviewDate) {
}
