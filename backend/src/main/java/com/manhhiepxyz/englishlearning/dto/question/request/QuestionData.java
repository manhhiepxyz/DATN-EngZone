package com.manhhiepxyz.englishlearning.dto.question.request;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.manhhiepxyz.englishlearning.config.Views;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class QuestionData {
    
    @JsonView(Views.Public.class)
    private String explanation;
}
