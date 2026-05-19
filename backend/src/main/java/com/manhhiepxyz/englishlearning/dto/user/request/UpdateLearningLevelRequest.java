package com.manhhiepxyz.englishlearning.dto.user.request;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Cập nhật trình độ tự chọn cho gợi ý lộ trình")
public class UpdateLearningLevelRequest {

    @NotNull(message = "Vui lòng chọn trình độ")
    @Schema(description = "Trình độ CEFR", example = "B1")
    private EnglishLevel englishLevel;
}
