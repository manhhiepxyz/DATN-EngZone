package com.manhhiepxyz.englishlearning.dto.question.response;

import lombok.Builder;
import java.util.List;

@Builder
public record WrongAnswerHubDto(
        List<WrongAnswerSessionSummaryDto> sessions,
        Integer remainingDailyAttempts,
        Integer dailyLimit,
        boolean isPremium
) {
}
