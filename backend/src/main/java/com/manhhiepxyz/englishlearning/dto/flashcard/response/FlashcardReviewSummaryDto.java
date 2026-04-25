package com.manhhiepxyz.englishlearning.dto.flashcard.response;

import lombok.Builder;

@Builder
public record FlashcardReviewSummaryDto(
        long totalNotebookCards,
        long dueCards,
        long reviewedToday,
        boolean completedForToday) {
}
