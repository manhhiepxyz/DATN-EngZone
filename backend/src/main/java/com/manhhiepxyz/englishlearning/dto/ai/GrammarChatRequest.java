package com.manhhiepxyz.englishlearning.dto.ai;

import com.manhhiepxyz.englishlearning.enums.ModuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GrammarChatRequest {

    @NotBlank(message = "Message is required")
    private String message;

    @NotNull(message = "Lesson ID is required")
    private Long lessonId;

    @NotNull(message = "Module type is required")
    private ModuleType moduleType;
}
