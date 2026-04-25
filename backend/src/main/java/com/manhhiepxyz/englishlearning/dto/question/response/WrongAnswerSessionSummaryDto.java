package com.manhhiepxyz.englishlearning.dto.question.response;

import com.manhhiepxyz.englishlearning.enums.ModuleType;
import lombok.Builder;

@Builder
public record WrongAnswerSessionSummaryDto(
        ModuleType moduleType,
        long totalPending,
        long totalResolved,
        String moduleDisplayName,
        String description) {
}
