package com.manhhiepxyz.englishlearning.controller.assessment;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.assessment.LevelAssessmentResultResponse;
import com.manhhiepxyz.englishlearning.dto.assessment.LevelAssessmentSubmitRequest;
import com.manhhiepxyz.englishlearning.dto.assessment.LevelAssessmentTestResponse;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.security.UserPrincipal;
import com.manhhiepxyz.englishlearning.service.test.LevelAssessmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Controller cho luồng tự đánh giá trình độ (Level Assessment) của User.
 * Path changed from /api/user/level-assessment to /api/assessment to avoid potential path conflicts.
 */
@RestController
@RequestMapping("/api/assessment")
@RequiredArgsConstructor
@Tag(name = "Level Assessment", description = "APIs cho user tự đánh giá trình độ")
@Slf4j
public class LevelAssessmentController {
    private final LevelAssessmentService levelAssessmentService;
    /**
     * Lấy bài thi đánh giá trình độ cho một level mục tiêu.
     * GET /api/assessment?targetLevel=B1
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Lấy đề bài đánh giá trình độ", description = "Sinh ngẫu nhiên bộ câu hỏi từ các topic assessment theo level mục tiêu")
    public ResponseEntity<CustomApiResponse<LevelAssessmentTestResponse>> getLevelAssessment(
            @RequestParam EnglishLevel targetLevel) {

        log.info("🎯 User requested level assessment for target level: {}", targetLevel);
        LevelAssessmentTestResponse response = levelAssessmentService.getLevelAssessment(targetLevel);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lấy đề thi thành công"));
    }

    /**
     * Nộp bài thi đánh giá trình độ.
     * POST /api/assessment/submit
     */
    @PostMapping("/submit")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Nộp bài đánh giá trình độ", description = "Chấm điểm và cập nhật level cho user nếu đạt yêu cầu")
    public ResponseEntity<CustomApiResponse<LevelAssessmentResultResponse>> submitAssessment(
            @Valid @RequestBody LevelAssessmentSubmitRequest submitRequest,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        log.info("User {} submitting level assessment for {}", currentUser.getUsername(),
                submitRequest.getTargetLevel());
        LevelAssessmentResultResponse response = levelAssessmentService.submitAssessment(submitRequest);

        String message = Boolean.TRUE.equals(response.getPassed())
                ? "Chúc mừng! Bạn đã hoàn thành bài đánh giá trình độ."
                : "Bạn đã hoàn thành bài đánh giá trình độ.";

        return ResponseEntity.ok(CustomApiResponse.success(response, message));
    }
}
