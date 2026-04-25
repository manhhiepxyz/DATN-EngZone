package com.manhhiepxyz.englishlearning.dto.question.request;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonView;
import com.manhhiepxyz.englishlearning.config.Views;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "DTO để TẠO MỚI câu hỏi ghép đôi (MATCHING)")
public class CreateMatchingDTO extends QuestionData {

    @NotNull
    @Size(min = 2)
    @JsonView(Views.Admin.class)
    private List<PairDTO> pairs;

    @JsonView(Views.Public.class)
    private List<String> leftItems;
    
    @JsonView(Views.Public.class)
    private List<String> rightItems;  // Will be shuffled
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class PairDTO {
        @NotBlank
        @JsonView(Views.Public.class)
        private String left;

        @NotBlank
        @JsonView(Views.Admin.class)
        private String right;
        

    }
}
