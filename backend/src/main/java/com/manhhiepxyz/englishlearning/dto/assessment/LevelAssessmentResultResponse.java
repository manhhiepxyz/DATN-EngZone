package com.manhhiepxyz.englishlearning.dto.assessment;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LevelAssessmentResultResponse {
    private EnglishLevel targetLevel;
    private Boolean passed;
    private Double score;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private Integer passThreshold;
    private String resultMessage;
    private String assessmentSummary;
}
