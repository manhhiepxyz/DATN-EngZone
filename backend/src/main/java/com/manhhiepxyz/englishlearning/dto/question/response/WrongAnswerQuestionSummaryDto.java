package com.manhhiepxyz.englishlearning.dto.question.response;

import com.manhhiepxyz.englishlearning.dto.question.request.QuestionData;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.enums.QuestionType;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record WrongAnswerQuestionSummaryDto(
        Long reviewId,
        Long questionId,
        QuestionType questionType,
        ParentType parentType,
        Long parentId,
        String questionText,
        int wrongCount,
        int reviewAttempts,
        LocalDateTime lastWrongAt,
        String lessonTitle,
        String lessonContent,
        String audioUrl,
        Integer timeLimit,
        String taskGroupName,
        String taskInstruction,
        QuestionData data,
        Integer masteryLevel,
        Integer consecutiveCorrectCount) {
}
