package com.manhhiepxyz.englishlearning.dto.question.response;

import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.enums.WrongAnswerReviewStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record WrongAnswerReviewItemDto(
        Long reviewId,
        ModuleType moduleType,
        ParentType parentType,
        Long parentId,
        Integer wrongCount,
        Integer reviewAttempts,
        WrongAnswerReviewStatus status,
        LocalDateTime firstWrongAt,
        LocalDateTime lastReviewedAt,
        QuestionResponseDTO question,
        String lessonTitle,
        String lessonContent,
        String audioUrl,
        Integer timeLimit,
        Integer masteryLevel,
        Integer consecutiveCorrectCount) {
}
