package com.manhhiepxyz.englishlearning.dto.question.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.enums.QuestionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateQuestionDTO {

    private Long id;

    @NotNull(message = "Parent type không được null")
    private ParentType parentType;

    @NotNull(message = "Parent ID không được null")
    private Long parentId;

    @Schema(description = "Nội dung câu hỏi", example = "What is the capital of Vietnam?")
    private String questionText;

    @NotNull(message = "Question type không được null")
    @Schema(description = "Loại câu hỏi", example = "MULTIPLE_CHOICE")
    private QuestionType questionType;

    @Positive(message = "Points phải là số dương")
    @Schema(description = "Điểm số", example = "2")
    private Integer points;

    @Schema(description = "Thứ tự hiển thị (tùy chọn, tự động nếu null)", example = "1")
    private Integer orderIndex;

    @Schema(description = "ID của TaskGroup (null = standalone question)", example = "5")
    private Long taskGroupId;

    @Schema(description = "Tên TaskGroup (dùng cho Excel import)", example = "Task 1: Reading")
    private String taskGroupName;

    @Schema(description = "Hướng dẫn cho TaskGroup", example = "Read the passage and choose the best answer")
    private String taskInstruction;

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "questionType")
    @JsonSubTypes({
            @JsonSubTypes.Type(value = CreateMultipleChoiceDTO.class, name = "MULTIPLE_CHOICE"),
            @JsonSubTypes.Type(value = CreateMultipleChoiceDTO.class, name = "TRUE_FALSE"),
            @JsonSubTypes.Type(value = CreateMultipleChoiceDTO.class, name = "COMPLETE_CONVERSATION"),
            @JsonSubTypes.Type(value = CreateMultipleChoiceDTO.class, name = "READING_COMPREHENSION"),
            @JsonSubTypes.Type(value = CreateMultipleChoiceDTO.class, name = "LISTENING_COMPREHENSION"),

            @JsonSubTypes.Type(value = CreateFillBlankDTO.class, name = "FILL_BLANK"),
            @JsonSubTypes.Type(value = CreateFillBlankDTO.class, name = "VERB_FORM"),
            @JsonSubTypes.Type(value = CreateFillBlankDTO.class, name = "TEXT_ANSWER"),

            @JsonSubTypes.Type(value = CreateErrorCorrectionDTO.class, name = "ERROR_CORRECTION"),
            @JsonSubTypes.Type(value = CreateMatchingDTO.class, name = "MATCHING"),
            @JsonSubTypes.Type(value = CreateSentenceBuildingDTO.class, name = "SENTENCE_BUILDING"),
            @JsonSubTypes.Type(value = CreateSentenceTransformationDTO.class, name = "SENTENCE_TRANSFORMATION"),
            @JsonSubTypes.Type(value = CreatePronunciationsDTO.class, name = "PRONUNCIATION"),

            @JsonSubTypes.Type(value = CreateOpenEndedDTO.class, name = "OPEN_ENDED"),
            @JsonSubTypes.Type(value = CreateOpenEndedDTO.class, name = "SPEAKING"),
            @JsonSubTypes.Type(value = CreateOpenEndedDTO.class, name = "WRITING_ESSAY")
    })
    @Valid
    @NotNull(message = "questionData không được để trống")
    private QuestionData data;
}
