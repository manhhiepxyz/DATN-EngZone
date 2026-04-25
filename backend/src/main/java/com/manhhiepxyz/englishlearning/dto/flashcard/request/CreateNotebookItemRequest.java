package com.manhhiepxyz.englishlearning.dto.flashcard.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateNotebookItemRequest {

    private Long topicId;

    @NotBlank(message = "Tu tieng Anh khong duoc de trong")
    @Size(max = 150, message = "Tu tieng Anh toi da 150 ky tu")
    private String englishWord;

    @NotBlank(message = "Nghia tieng Viet khong duoc de trong")
    @Size(max = 500, message = "Nghia tieng Viet toi da 500 ky tu")
    private String vietnameseMeaning;

    @Size(max = 120, message = "Phien am toi da 120 ky tu")
    private String pronunciation;

    @Size(max = 1000, message = "Vi du toi da 1000 ky tu")
    private String exampleSentence;
}
