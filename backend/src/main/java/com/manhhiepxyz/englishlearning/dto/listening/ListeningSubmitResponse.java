package com.manhhiepxyz.englishlearning.dto.listening;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.manhhiepxyz.englishlearning.dto.question.helper.QuestionResultDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ✅ Response sau khi nộp bài Listening
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Listening Submit Response - Kết quả nộp bài nghe")
public class ListeningSubmitResponse {

        // ═══════════════════════════════════════════════════════════
        // BASIC INFO
        // ═══════════════════════════════════════════════════════════

        @Schema(description = "ID bài học", example = "1")
        private Long lessonId;

        @Schema(description = "Tiêu đề bài học", example = "Daily Conversation")
        private String lessonTitle;

        // ═══════════════════════════════════════════════════════════
        // SCORE INFO
        // ═══════════════════════════════════════════════════════════

        @Schema(description = "Tổng số câu hỏi", example = "10")
        private Integer totalQuestions;

        @Schema(description = "Số câu trả lời đúng", example = "8")
        private Integer correctCount;

        @Schema(description = "Tổng điểm đạt được", example = "80")
        private Integer totalScore;

        @Schema(description = "Phần trăm điểm", example = "80.0")
        private Double scorePercentage;

        @Schema(description = "Có hoàn thành bài học không", example = "true")
        private Boolean isPassed;

        // ═══════════════════════════════════════════════════════════
        // REWARDS & UNLOCK
        // ═══════════════════════════════════════════════════════════

        @Schema(description = "Điểm thưởng nhận được", example = "50")
        private Integer pointsEarned;

        @Schema(description = "Có bài học tiếp theo được mở khóa không", example = "true")
        private Boolean hasUnlockedNext;

        @Schema(description = "ID bài học tiếp theo (nếu có)", example = "2")
        private Long nextLessonId;

        @Schema(description = "ID chủ đề tiếp theo (nếu hoàn thành chủ đề hiện tại)", example = "3")
        private Long nextTopicId;

        @Schema(description = "Tên chủ đề tiếp theo", example = "Daily Routines")
        private String nextTopicName;

        // ═══════════════════════════════════════════════════════════
        // DETAILED RESULTS
        // ═══════════════════════════════════════════════════════════

        @Schema(description = "Chi tiết kết quả từng câu hỏi")
        private List<QuestionResultDTO> results;

        public static ListeningSubmitResponse of(
                        Long lessonId,
                        String lessonTitle,
                        Integer totalQuestions,
                        Integer correctCount,
                        Integer totalScore,
                        Double scorePercentage,
                        Boolean isPassed,
                        Integer pointsEarned,
                        Boolean hasUnlockedNext,
                        Long nextLessonId,
                        Long nextTopicId,
                        String nextTopicName,
                        List<QuestionResultDTO> results) {

                return ListeningSubmitResponse.builder()
                                .lessonId(lessonId)
                                .lessonTitle(lessonTitle)
                                .totalQuestions(totalQuestions)
                                .correctCount(correctCount)
                                .totalScore(totalScore)
                                .scorePercentage(scorePercentage)
                                .isPassed(isPassed)
                                .pointsEarned(pointsEarned)
                                .hasUnlockedNext(hasUnlockedNext)
                                .nextLessonId(nextLessonId)
                                .nextTopicId(nextTopicId)
                                .nextTopicName(nextTopicName)
                                .results(results)
                                .build();
        }
}
