package com.manhhiepxyz.englishlearning.dto.question.response;

import com.manhhiepxyz.englishlearning.enums.ModuleType;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record WrongAnswerReviewSessionDto(
        ModuleType moduleFilter,
        Long totalPending,
        Long filteredPending,
        Map<String, Long> pendingCounts,
        List<WrongAnswerReviewItemDto> items) {
}
