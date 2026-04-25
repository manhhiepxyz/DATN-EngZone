package com.manhhiepxyz.englishlearning.controller.flashcard;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.flashcard.request.CreateFlashcardTopicRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.request.CreateNotebookItemRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.request.FlashcardRatingRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.request.GenerateFlashcardsWithAiRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardAiGenerationResponseDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardDueResponseDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardReviewItemDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardReviewResultDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardReviewSummaryDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardTopicDto;
import com.manhhiepxyz.englishlearning.security.UserPrincipal;
import com.manhhiepxyz.englishlearning.service.flashcard.FlashcardAiGenerationService;
import com.manhhiepxyz.englishlearning.service.flashcard.FlashcardReviewService;
import com.manhhiepxyz.englishlearning.service.flashcard.FlashcardTopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user/flashcards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Flashcard", description = "API on tap bang flashcard cho user")
@SecurityRequirement(name = "bearerAuth")
public class FlashcardController {

    private final FlashcardReviewService flashcardReviewService;
    private final FlashcardTopicService flashcardTopicService;
    private final FlashcardAiGenerationService flashcardAiGenerationService;

    @GetMapping("/topics")
    @Operation(summary = "Lay danh sach chu de flashcard cua user")
    public ResponseEntity<CustomApiResponse<List<FlashcardTopicDto>>> getTopics(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) String type) {
        List<FlashcardTopicDto> response = flashcardTopicService.getTopics(currentUser.getId(), type);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lay danh sach chu de flashcard thanh cong"));
    }

    @PostMapping("/topics")
    @Operation(summary = "Tao chu de flashcard moi")
    public ResponseEntity<CustomApiResponse<FlashcardTopicDto>> createTopic(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CreateFlashcardTopicRequest request) {
        FlashcardTopicDto response = flashcardTopicService.createTopic(currentUser.getId(), request);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Tao chu de flashcard thanh cong"));
    }

    @PostMapping("/topics/{topicId}/subscribe")
    @Operation(summary = "Dang ky hoc mot chu de flashcard")
    public ResponseEntity<CustomApiResponse<Void>> subscribe(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long topicId) {
        flashcardTopicService.subscribe(currentUser.getId(), topicId);
        return ResponseEntity.ok(CustomApiResponse.success(null, "Dang ky hoc chu de thanh cong"));
    }

    @PostMapping("/topics/{topicId}/unsubscribe")
    @Operation(summary = "Huy dang ky hoc mot chu de flashcard")
    public ResponseEntity<CustomApiResponse<Void>> unsubscribe(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long topicId) {
        flashcardTopicService.unsubscribe(currentUser.getId(), topicId);
        return ResponseEntity.ok(CustomApiResponse.success(null, "Huy dang ky hoc chu de thanh cong"));
    }

    @GetMapping("/notebook")
    @Operation(summary = "Lay danh sach tu trong so tay")
    public ResponseEntity<CustomApiResponse<List<FlashcardReviewItemDto>>> getNotebookItems(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long topicId) {
        List<FlashcardReviewItemDto> response = flashcardReviewService.getNotebookItems(currentUser.getId(), topicId);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lay so tay tu vung thanh cong"));
    }

    @PostMapping("/notebook")
    @Operation(summary = "Them tu vung vao so tay")
    public ResponseEntity<CustomApiResponse<FlashcardReviewItemDto>> addNotebookItem(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CreateNotebookItemRequest request) {
        FlashcardReviewItemDto response = flashcardReviewService.addNotebookItem(currentUser.getId(), request);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Them tu vung vao so tay thanh cong"));
    }

    @GetMapping("/review/due")
    @Operation(summary = "Lay danh sach the den han on tap")
    public ResponseEntity<CustomApiResponse<FlashcardDueResponseDto>> getDueCards(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(required = false) Long topicId) {
        FlashcardDueResponseDto response = flashcardReviewService.getDueCards(currentUser.getId(), limit, topicId);
        return ResponseEntity.ok(CustomApiResponse.success(response, response.message()));
    }

    @GetMapping("/review/study")
    @Operation(summary = "Lay danh sach the cho che do on chu dong")
    public ResponseEntity<CustomApiResponse<List<FlashcardReviewItemDto>>> getStudyCards(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(required = false) Long topicId,
            @RequestParam(defaultValue = "all") String mode,
            @RequestParam(defaultValue = "recent") String order) {
        List<FlashcardReviewItemDto> response = flashcardReviewService
                .getStudyCards(currentUser.getId(), limit, topicId, mode, order);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lay danh sach the hoc chu dong thanh cong"));
    }

    @PostMapping("/review/{notebookItemId}/rate")
    @Operation(summary = "Danh gia muc do nho cua the")
    public ResponseEntity<CustomApiResponse<FlashcardReviewResultDto>> rateCard(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long notebookItemId,
            @Valid @RequestBody FlashcardRatingRequest request) {
        FlashcardReviewResultDto response = flashcardReviewService
                .rateCard(currentUser.getId(), notebookItemId, request.getDifficulty());
        return ResponseEntity.ok(CustomApiResponse.success(response, response.message()));
    }

    @PatchMapping("/notebook/{notebookItemId}/star")
    @Operation(summary = "Danh dau bo danh dau sao cho mot the tu")
    public ResponseEntity<CustomApiResponse<FlashcardReviewItemDto>> setStarred(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long notebookItemId,
            @RequestParam(required = false) Boolean starred) {
        FlashcardReviewItemDto response = flashcardReviewService
                .setStarred(currentUser.getId(), notebookItemId, starred);
        String message = Boolean.TRUE.equals(response.isStarred())
                ? "Da danh dau sao cho the"
                : "Da bo danh dau sao cho the";
        return ResponseEntity.ok(CustomApiResponse.success(response, message));
    }

    @GetMapping("/review/summary")
    @Operation(summary = "Tong quan buoi on flashcard")
    public ResponseEntity<CustomApiResponse<FlashcardReviewSummaryDto>> getSummary(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long topicId) {
        FlashcardReviewSummaryDto response = flashcardReviewService.getSummary(currentUser.getId(), topicId);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lay tong quan on tap thanh cong"));
    }

    @PostMapping("/ai/generate")
    @Operation(summary = "AI tao danh sach tu vung cho chu de flashcard cua user")
    public ResponseEntity<CustomApiResponse<FlashcardAiGenerationResponseDto>> generateFlashcardsWithAi(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody GenerateFlashcardsWithAiRequest request) throws Exception {
        FlashcardAiGenerationResponseDto response = flashcardAiGenerationService
                .generateFlashcards(currentUser.getId(), request);
        return ResponseEntity.ok(CustomApiResponse.success(response, "AI da tao danh sach tu vung thanh cong"));
    }
}
