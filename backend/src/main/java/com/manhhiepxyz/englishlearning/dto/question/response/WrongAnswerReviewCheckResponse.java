package com.manhhiepxyz.englishlearning.dto.question.response;

import com.manhhiepxyz.englishlearning.dto.question.helper.QuestionResultDTO;
import lombok.Builder;

@Builder
public record WrongAnswerReviewCheckResponse(
        WrongAnswerReviewItemDto item,
        QuestionResultDTO result,
        Boolean resolved,
        Integer pointsEarned,
        Long remainingPending,
        Integer remainingDailyAttempts,
        Boolean premiumUser) {
}
