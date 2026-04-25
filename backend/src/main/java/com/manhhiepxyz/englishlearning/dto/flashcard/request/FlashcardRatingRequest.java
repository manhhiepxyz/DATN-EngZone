package com.manhhiepxyz.englishlearning.dto.flashcard.request;

import com.manhhiepxyz.englishlearning.enums.FlashcardDifficulty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FlashcardRatingRequest {

    @NotNull(message = "Mức độ ghi nhớ không được để trống")
    private FlashcardDifficulty difficulty;
}
