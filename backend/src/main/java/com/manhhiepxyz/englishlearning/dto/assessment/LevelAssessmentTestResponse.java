package com.manhhiepxyz.englishlearning.dto.assessment;

import com.manhhiepxyz.englishlearning.dto.question.response.QuestionResponseDTO;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LevelAssessmentTestResponse {
    private EnglishLevel targetLevel;
    private List<LevelAssessmentSection> sections;
    private Integer totalQuestions;
    private Integer timeLimitSeconds;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LevelAssessmentSection {
        private String sectionType;
        private String title;
        private String content;
        private String contentTranslation;
        private String audioUrl;
        private String transcript;
        private String transcriptTranslation;
        private List<QuestionResponseDTO> questions;
    }
}
