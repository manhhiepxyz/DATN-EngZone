package com.manhhiepxyz.englishlearning.dto.common;

import com.manhhiepxyz.englishlearning.dto.question.helper.QuestionResultDTO;
import lombok.Builder;

import java.util.List;

@Builder
public record SubmitResultDTO(
    Integer totalQuestions,
    Integer correctCount,
    Integer totalScore,
    Double scorePercentage,
    Boolean isPassed,
    Integer pointsEarned,
    Boolean hasUnlockedNext,
    Long nextLessonId,
    Long nextTopicId,
    String nextTopicName,
    List<QuestionResultDTO> results
) {}