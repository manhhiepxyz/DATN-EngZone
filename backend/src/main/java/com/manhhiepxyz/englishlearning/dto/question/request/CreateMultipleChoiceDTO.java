package com.manhhiepxyz.englishlearning.dto.question.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonView;
import com.manhhiepxyz.englishlearning.config.Views;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "DTO để TẠO MỚI câu hỏi trắc nghiệm (MULTIPLE_CHOICE)")
public class CreateMultipleChoiceDTO extends QuestionData {

    @NotNull(message = "Options không được null")
    @Size(min = 2, message = "Cần ít nhất 2 options")
    @JsonView(Views.Public.class)
    private List<OptionDTO> options;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Đáp án cho câu hỏi trắc nghiệm")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class OptionDTO {
        @NotBlank(message = "Text không được trống")
        @Schema(description = "Nội dung đáp án", example = "Đáp án A")
        @JsonView(Views.Public.class)
        private String text;

        @Schema(description = "Đáp án đúng hay không", example = "true")
        @JsonView(Views.Admin.class)
        private Boolean isCorrect = false;
        


        public Boolean getIsCorrect() {
            return isCorrect;
        }
        
        public void setIsCorrect(Boolean isCorrect) {
            this.isCorrect = isCorrect != null ? isCorrect : false;
        }
    }
}
