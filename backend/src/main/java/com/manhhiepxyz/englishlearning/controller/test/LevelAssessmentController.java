package com.manhhiepxyz.englishlearning.controller.test;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.service.test.LevelAssessmentService;
import com.manhhiepxyz.englishlearning.service.test.LevelAssessmentService.LevelAssessmentResultResponse;
import com.manhhiepxyz.englishlearning.service.test.LevelAssessmentService.LevelAssessmentSubmitRequest;
import com.manhhiepxyz.englishlearning.service.test.LevelAssessmentService.LevelAssessmentTestResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/user/level-assessment")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Level Assessment", description = "API tự đánh giá trình độ theo level mục tiêu")
public class LevelAssessmentController {

    private final LevelAssessmentService levelAssessmentService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Lấy đề tự đánh giá theo level",
            description = "Trả về bộ đề Grammar, Reading, Listening dành riêng cho level người dùng muốn thử.")
    public ResponseEntity<LevelAssessmentTestResponse> getLevelAssessment(
            @Parameter(description = "Level muốn tự đánh giá", required = true)
            @RequestParam EnglishLevel targetLevel) {
        log.info("User requesting level assessment for {}", targetLevel);

        LevelAssessmentTestResponse response = levelAssessmentService.getLevelAssessment(targetLevel);

        log.info("Level assessment generated for {}: {} questions, {} sections",
                targetLevel, response.getTotalQuestions(), response.getSections().size());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Nộp bài tự đánh giá",
            description = "Chấm điểm bài test của level mục tiêu và trả về kết quả đạt/chưa đạt để user tự tham khảo.")
    public ResponseEntity<LevelAssessmentResultResponse> submitAssessment(
            @Valid @RequestBody LevelAssessmentSubmitRequest request) {
        log.info("User submitting level assessment for {} with {} answers",
                request.getTargetLevel(),
                request.getAnswers() != null ? request.getAnswers().size() : 0);

        LevelAssessmentResultResponse result = levelAssessmentService.submitAssessment(request);

        log.info("Level assessment completed for {}: score={}%, passed={}",
                result.getTargetLevel(), result.getScore(), result.getPassed());

        return ResponseEntity.ok(result);
    }
}
