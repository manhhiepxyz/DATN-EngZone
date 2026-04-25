package com.manhhiepxyz.englishlearning.controller.question;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.question.request.SubmitAnswerRequest;
import com.manhhiepxyz.englishlearning.dto.question.response.WrongAnswerHubDto;
import com.manhhiepxyz.englishlearning.dto.question.response.WrongAnswerReviewCheckResponse;
import com.manhhiepxyz.englishlearning.dto.question.response.WrongAnswerReviewSessionDto;
import com.manhhiepxyz.englishlearning.dto.question.response.WrongAnswerSessionDetailDto;
import com.manhhiepxyz.englishlearning.dto.question.response.WrongAnswerSessionSummaryDto;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.security.UserPrincipal;
import com.manhhiepxyz.englishlearning.service.question.WrongAnswerReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user/question-review")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Wrong Answer Review", description = "API on tap cau sai cho user")
@SecurityRequirement(name = "bearerAuth")
public class WrongAnswerReviewController {

    private final WrongAnswerReviewService wrongAnswerReviewService;

    @GetMapping("/pending")
    @Operation(summary = "Lay danh sach cau sai can on tap")
    public ResponseEntity<CustomApiResponse<WrongAnswerReviewSessionDto>> getPendingReviews(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) ModuleType moduleType) {
        WrongAnswerReviewSessionDto response = wrongAnswerReviewService.getPendingReviews(currentUser.getId(), moduleType);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lay danh sach cau sai thanh cong"));
    }

    @GetMapping("/generate-session")
    @Operation(summary = "Phat sinh phiên on tap ngau nhien")
    public ResponseEntity<CustomApiResponse<WrongAnswerReviewSessionDto>> generateSession(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) ModuleType moduleType,
            @RequestParam(defaultValue = "10") int limit) {
        WrongAnswerReviewSessionDto response = wrongAnswerReviewService.generatePracticeSession(
                currentUser.getId(), moduleType, limit);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Phat sinh phiên on tap thanh cong"));
    }

    @PostMapping("/start-session")
    @Operation(summary = "Bat dau mot phiên on tap (tru 1 luot dung)")
    public ResponseEntity<CustomApiResponse<Void>> startSession(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        wrongAnswerReviewService.startSession(currentUser.getId());
        return ResponseEntity.ok(CustomApiResponse.success(null, "Bat dau phiên thanh cong"));
    }

    @PostMapping("/{reviewId}/check")
    @Operation(summary = "Kiem tra lai mot cau sai")
    public ResponseEntity<CustomApiResponse<WrongAnswerReviewCheckResponse>> checkReview(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long reviewId,
            @Valid @RequestBody SubmitAnswerRequest answer) {
        WrongAnswerReviewCheckResponse response = wrongAnswerReviewService.checkReview(currentUser.getId(), reviewId,
                answer);
        String message = Boolean.TRUE.equals(response.resolved())
                ? "Ban da khac phuc thanh cong cau sai nay"
                : "Cau nay van can on tap them";
        return ResponseEntity.ok(CustomApiResponse.success(response, message));
    }

    @GetMapping("/sessions")
    @Operation(summary = "Lay danh sach phiên on tap theo kỹ năng và thông tin giới hạn")
    public ResponseEntity<CustomApiResponse<WrongAnswerHubDto>> getHubOverview(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        WrongAnswerHubDto hub = wrongAnswerReviewService.getHubOverview(currentUser.getId());
        return ResponseEntity.ok(CustomApiResponse.success(hub, "Lay thong tin hub thanh cong"));
    }

    @GetMapping("/sessions/{moduleType}")
    @Operation(summary = "Lay chi tiet phiên on tap theo kỹ năng (max 30 cau)")
    public ResponseEntity<CustomApiResponse<WrongAnswerSessionDetailDto>> getSessionDetail(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable ModuleType moduleType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        WrongAnswerSessionDetailDto session = wrongAnswerReviewService.getSessionDetail(
                currentUser.getId(), moduleType, page, size);
        return ResponseEntity.ok(CustomApiResponse.success(session, "Lay chi tiet phiên thanh cong"));
    }
}
