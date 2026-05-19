package com.manhhiepxyz.englishlearning.dto.flashcard.admin;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateSystemFlashcardTopicRequest {

    @NotBlank(message = "Ten chu de khong duoc de trong")
    @Size(max = 120, message = "Ten chu de toi da 120 ky tu")
    private String name;

    @Size(max = 500, message = "Mo ta chu de toi da 500 ky tu")
    private String description;

    @NotNull(message = "Cap do khong duoc de trong")
    private EnglishLevel level;
}
