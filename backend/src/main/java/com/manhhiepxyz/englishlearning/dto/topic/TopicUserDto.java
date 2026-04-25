package com.manhhiepxyz.englishlearning.dto.topic;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TopicUserDto {
    private Long id;
    private String name;
    private String description;
    private ModuleType moduleType;
    private Integer orderIndex;
    
    // Thống kê tiến độ
    private Integer totalLessons;
    private Integer completedLessons;
    private Integer completionPercentage;

    private EnglishLevel levelRequired; 
    private String levelLabel;  // e.g., "A1 - Beginner"
    private String imageUrl;    // e.g., emoji icon
    private Integer estimatedMinutes;
    
    private Boolean isLocked;
    private String lockMessage; 
    private String status;
    private Long nextLessonId;
    private String nextLessonTitle;

    // List chứa bài học (ListeningLessonDTO, ReadingLessonDTO...)
    private List<?> lessons; 

    private Boolean isAssessment;
}
