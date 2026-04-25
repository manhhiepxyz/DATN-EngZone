package com.manhhiepxyz.englishlearning.dto.user.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardResponse {
    private List<UserLeaderboardDto> topUsers;
    private UserLeaderboardDto currentUserRank;
}
