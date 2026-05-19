package com.manhhiepxyz.englishlearning.dto.reading;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.manhhiepxyz.englishlearning.dto.question.helper.QuestionResultDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReadingSubmitResponse {

        @Schema(description = "ID bài đọc")
        private Long lessonId;

        @Schema(description = "Tiêu đề bài đọc")
        private String lessonTitle;

        @Schema(description = "Tổng số câu hỏi")
        private Integer totalQuestions;

        @Schema(description = "Số câu trả lời đúng")
        private Integer correctCount;

        @Schema(description = "Tổng điểm đạt được")
        private Integer totalScore;

        @Schema(description = "Phần trăm điểm")
        private Double scorePercentage;

        @Schema(description = "Có hoàn thành bài học không")
        private Boolean isCompleted;

        @Schema(description = "Điểm thưởng nhận được")
        private Integer pointsEarned;

        @Schema(description = "Có bài học tiếp theo được mở khóa không")
        private Boolean hasNextLesson;

        @Schema(description = "ID bài học tiếp theo (nếu có)")
        private Long nextLessonId;

        @Schema(description = "ID chủ đề tiếp theo (nếu hoàn thành chủ đề hiện tại)")
        private Long nextTopicId;

        @Schema(description = "Tên chủ đề tiếp theo")
        private String nextTopicName;

        @Schema(description = "Chi tiết kết quả từng câu hỏi")
        private List<QuestionResultDTO> results;

        public static ReadingSubmitResponse of(
                        Long lessonId,
                        String lessonTitle,
                        int totalQuestions,
                        int correctCount,
                        int totalScore,
                        double scorePercentage,
                        boolean isCompleted,
                        int pointsEarned,
                        boolean hasNextLesson,
                        Long nextLessonId,
                        Long nextTopicId,
                        String nextTopicName,
                        List<QuestionResultDTO> results) {

                return ReadingSubmitResponse.builder()
                                .lessonId(lessonId)
                                .lessonTitle(lessonTitle)
                                .totalQuestions(totalQuestions)
                                .correctCount(correctCount)
                                .totalScore(totalScore)
                                .scorePercentage(scorePercentage)
                                .isCompleted(isCompleted)
                                .pointsEarned(pointsEarned)
                                .hasNextLesson(hasNextLesson)
                                .nextLessonId(nextLessonId)
                                .nextTopicId(nextTopicId)
                                .nextTopicName(nextTopicName)
                                .results(results)
                                .build();
        }
}
