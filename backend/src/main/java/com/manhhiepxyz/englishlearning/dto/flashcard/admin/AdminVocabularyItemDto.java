package com.manhhiepxyz.englishlearning.dto.flashcard.admin;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AdminVocabularyItemDto {
    private Long id;
    private Long topicId;
    private String topicName;
    private String englishWord;
    private String vietnameseMeaning;
    private String pronunciation;
    private String exampleSentence;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
