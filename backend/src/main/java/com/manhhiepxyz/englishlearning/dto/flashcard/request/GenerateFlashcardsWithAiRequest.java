package com.manhhiepxyz.englishlearning.dto.flashcard.request;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GenerateFlashcardsWithAiRequest {

    @NotNull(message = "Topic id khong duoc de trong")
    private Long topicId;

    @NotBlank(message = "Yeu cau tao tu vung khong duoc de trong")
    @Size(max = 2000, message = "Yeu cau tao tu vung toi da 2000 ky tu")
    private String instruction;

    @Min(value = 3, message = "So luong tu toi thieu la 3")
    @Max(value = 30, message = "So luong tu toi da la 30")
    private Integer wordCount = 10;

    private EnglishLevel level;
}
