package com.manhhiepxyz.englishlearning.dto.user.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {
    @Size(max = 100)
    private String fullName;
    
    @Size(max = 500)
    private String avatarUrl;
}
