package com.manhhiepxyz.englishlearning.dto.flashcard.admin;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class VocabularyImportResultDto {
    private int imported;
    private int skippedDuplicates;
    private int failed;
    private List<VocabularyImportErrorDto> errors;

    @Data
    @Builder
    public static class VocabularyImportErrorDto {
        private int row;
        private String message;
    }
}
