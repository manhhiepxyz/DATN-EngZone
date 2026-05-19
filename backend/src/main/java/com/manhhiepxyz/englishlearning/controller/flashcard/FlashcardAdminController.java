package com.manhhiepxyz.englishlearning.controller.flashcard;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.PaginatedResponse;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.AdminFlashcardTopicDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.AdminVocabularyItemDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.CreateAdminVocabularyRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.CreateSystemFlashcardTopicRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.UpdateAdminVocabularyRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.UpdateSystemFlashcardTopicRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.VocabularyImportResultDto;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.service.flashcard.FlashcardAdminService;
import com.manhhiepxyz.englishlearning.service.flashcard.FlashcardVocabularyImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@RestController
@RequestMapping("/api/admin/flashcards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Flashcard Admin", description = "Quan ly chu de va tu vung he thong")
@SecurityRequirement(name = "bearerAuth")
public class FlashcardAdminController {

    private final FlashcardAdminService flashcardAdminService;
    private final FlashcardVocabularyImportService vocabularyImportService;

    @GetMapping("/topics")
    @Operation(summary = "Danh sach chu de flashcard he thong")
    public ResponseEntity<CustomApiResponse<PaginatedResponse<AdminFlashcardTopicDto>>> getTopics(
            @RequestParam EnglishLevel level,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "createdAt:desc") String sort) {
        PaginatedResponse<AdminFlashcardTopicDto> response = flashcardAdminService.getSystemTopics(
                level, isActive, search, page, size, sort);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lay danh sach chu de thanh cong"));
    }

    @GetMapping("/topics/{id}")
    @Operation(summary = "Chi tiet chu de flashcard he thong")
    public ResponseEntity<CustomApiResponse<AdminFlashcardTopicDto>> getTopicById(@PathVariable Long id) {
        return ResponseEntity.ok(CustomApiResponse.success(
                flashcardAdminService.getSystemTopicById(id), "Lay chi tiet chu de thanh cong"));
    }

    @PostMapping("/topics")
    @Operation(summary = "Tao chu de flashcard he thong")
    public ResponseEntity<CustomApiResponse<AdminFlashcardTopicDto>> createTopic(
            @Valid @RequestBody CreateSystemFlashcardTopicRequest request) {
        return ResponseEntity.ok(CustomApiResponse.success(
                flashcardAdminService.createSystemTopic(request), "Tao chu de thanh cong"));
    }

    @PutMapping("/topics/{id}")
    @Operation(summary = "Cap nhat chu de flashcard he thong")
    public ResponseEntity<CustomApiResponse<AdminFlashcardTopicDto>> updateTopic(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSystemFlashcardTopicRequest request) {
        return ResponseEntity.ok(CustomApiResponse.success(
                flashcardAdminService.updateSystemTopic(id, request), "Cap nhat chu de thanh cong"));
    }

    @PatchMapping("/topics/{id}/toggle")
    @Operation(summary = "Bat/tat chu de flashcard he thong")
    public ResponseEntity<CustomApiResponse<AdminFlashcardTopicDto>> toggleTopic(@PathVariable Long id) {
        return ResponseEntity.ok(CustomApiResponse.success(
                flashcardAdminService.toggleSystemTopic(id), "Cap nhat trang thai chu de thanh cong"));
    }

    @DeleteMapping("/topics/{id}")
    @Operation(summary = "Xoa mem chu de flashcard he thong")
    public ResponseEntity<CustomApiResponse<Void>> deleteTopic(@PathVariable Long id) {
        flashcardAdminService.deleteSystemTopic(id);
        return ResponseEntity.ok(CustomApiResponse.success(null, "Xoa chu de thanh cong"));
    }

    @GetMapping("/topics/{topicId}/items")
    @Operation(summary = "Danh sach tu vung theo chu de")
    public ResponseEntity<CustomApiResponse<PaginatedResponse<AdminVocabularyItemDto>>> getVocabularyItems(
            @PathVariable Long topicId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "createdAt:asc") String sort) {
        PaginatedResponse<AdminVocabularyItemDto> response = flashcardAdminService.getVocabularyItems(
                topicId, isActive, search, page, size, sort);
        return ResponseEntity.ok(CustomApiResponse.success(response, "Lay danh sach tu vung thanh cong"));
    }

    @PostMapping("/topics/{topicId}/items")
    @Operation(summary = "Them tu vung vao chu de he thong")
    public ResponseEntity<CustomApiResponse<AdminVocabularyItemDto>> addVocabularyItem(
            @PathVariable Long topicId,
            @Valid @RequestBody CreateAdminVocabularyRequest request) {
        return ResponseEntity.ok(CustomApiResponse.success(
                flashcardAdminService.addVocabularyItem(topicId, request), "Them tu vung thanh cong"));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Cap nhat tu vung he thong")
    public ResponseEntity<CustomApiResponse<AdminVocabularyItemDto>> updateVocabularyItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateAdminVocabularyRequest request) {
        return ResponseEntity.ok(CustomApiResponse.success(
                flashcardAdminService.updateVocabularyItem(itemId, request), "Cap nhat tu vung thanh cong"));
    }

    @PatchMapping("/items/{itemId}/toggle")
    @Operation(summary = "Bat/tat tu vung he thong")
    public ResponseEntity<CustomApiResponse<AdminVocabularyItemDto>> toggleVocabularyItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(CustomApiResponse.success(
                flashcardAdminService.toggleVocabularyItem(itemId), "Cap nhat trang thai tu vung thanh cong"));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Xoa mem tu vung he thong")
    public ResponseEntity<CustomApiResponse<Void>> deleteVocabularyItem(@PathVariable Long itemId) {
        flashcardAdminService.deleteVocabularyItem(itemId);
        return ResponseEntity.ok(CustomApiResponse.success(null, "Xoa tu vung thanh cong"));
    }

    @PostMapping(value = "/topics/{topicId}/items/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import tu vung tu Excel/CSV")
    public ResponseEntity<CustomApiResponse<VocabularyImportResultDto>> importVocabulary(
            @PathVariable Long topicId,
            @RequestParam("file") MultipartFile file) throws IOException {
        VocabularyImportResultDto result = vocabularyImportService.importVocabulary(topicId, file);
        return ResponseEntity.ok(CustomApiResponse.success(result, "Import tu vung hoan tat"));
    }

    @GetMapping("/topics/{topicId}/items/import-template")
    @Operation(summary = "Tai file mau import tu vung")
    public ResponseEntity<InputStreamResource> downloadImportTemplate(@PathVariable Long topicId) throws IOException {
        flashcardAdminService.getSystemTopicById(topicId);
        ByteArrayInputStream template = vocabularyImportService.generateImportTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=vocabulary-import-template.xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(template));
    }
}
