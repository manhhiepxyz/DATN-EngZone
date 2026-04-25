package com.manhhiepxyz.englishlearning.dto.question.response;

import com.manhhiepxyz.englishlearning.enums.ModuleType;
import lombok.Builder;

import java.util.List;

@Builder
public record WrongAnswerSessionDetailDto(
        ModuleType moduleType,
        String moduleDisplayName,
        long totalPending,
        long currentPage,
        long totalPages,
        long itemsOnThisPage,
        List<WrongAnswerQuestionSummaryDto> questions) {
}
