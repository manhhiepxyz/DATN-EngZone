package com.manhhiepxyz.englishlearning.dto.assessment;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LevelAssessmentSubmitRequest {
    private EnglishLevel targetLevel;
    private Integer totalQuestions;
    private List<AnswerSubmission> answers;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerSubmission {
        private Long questionId;
        private List<Long> selectedOptions;
        private String textAnswer;
    }
}
