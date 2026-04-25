package com.manhhiepxyz.englishlearning.dto.user.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLeaderboardDto {
    private Long rank;
    private Long userId;
    private String username;
    private String fullName;
    private String avatarUrl;
    private int totalPoints;
}
