package com.manhhiepxyz.englishlearning.controller.test;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.topic.TopicDto;
import com.manhhiepxyz.englishlearning.dto.topic.request.CreateTopicRequest;
import com.manhhiepxyz.englishlearning.dto.topic.request.UpdateTopicRequest;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.service.topic.TopicService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin controller quản lý nội dung Level Assessment.
 * Tách hoàn toàn với nội dung học tập thông thường - chỉ thao tác với topic có isAssessment=true.
 *
 * Endpoint prefix: /api/admin/level-assessment
 */
@RestController
@RequestMapping("/api/admin/level-assessment")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Level Assessment Admin", description = "Admin quản lý nội dung đánh giá trình độ (Level Assessment)")
@Slf4j
public class LevelAssessmentAdminController {

    private final TopicService topicService;

    // ==================== GET ====================

    /**
     * Lấy tất cả Assessment Topics (mọi module, mọi level).
     * GET /api/admin/level-assessment/topics
     */
    @GetMapping("/topics")
    @Operation(summary = "Lấy tất cả Assessment Topics",
               description = "Trả về tất cả topic có isAssessment=true, sắp xếp theo module -> level -> orderIndex")
    public ResponseEntity<CustomApiResponse<List<TopicDto>>> getAllAssessmentTopics() {
        List<TopicDto> topics = topicService.getAllAssessmentTopics();
        log.info("📋 Admin requested all assessment topics: {} found", topics.size());
        return ResponseEntity.ok(CustomApiResponse.success(topics, "Lấy danh sách Assessment Topics thành công"));
    }

    /**
     * Lấy Assessment Topics theo module và level.
     * GET /api/admin/level-assessment/topics/{moduleType}/{level}
     */
    @GetMapping("/topics/{moduleType}/{level}")
    @Operation(summary = "Lấy Assessment Topics theo module và level")
    public ResponseEntity<CustomApiResponse<List<TopicDto>>> getAssessmentTopicsByModuleAndLevel(
            @PathVariable ModuleType moduleType,
            @PathVariable EnglishLevel level) {

        List<TopicDto> topics = topicService.getAssessmentTopicsByModuleAndLevel(moduleType, level);
        log.info("📋 Assessment topics for {}/{}: {} found", moduleType, level, topics.size());
        return ResponseEntity.ok(CustomApiResponse.success(topics, "Lấy Assessment Topics thành công"));
    }

    /**
     * Lấy thông tin một Assessment Topic.
     * GET /api/admin/level-assessment/topics/detail/{topicId}
     */
    @GetMapping("/topics/detail/{topicId}")
    @Operation(summary = "Lấy chi tiết một Assessment Topic")
    public ResponseEntity<CustomApiResponse<TopicDto>> getAssessmentTopicById(@PathVariable Long topicId) {
        TopicDto topic = topicService.getTopicById(topicId);
        return ResponseEntity.ok(CustomApiResponse.success(topic, "Success"));
    }

    // ==================== CREATE ====================

    /**
     * Tạo Assessment Topic cho một module và level cụ thể.
     * POST /api/admin/level-assessment/topics/{moduleType}
     *
     * isAssessment sẽ được force = true, bỏ qua giá trị trong request body nếu có.
     */
    @PostMapping("/topics/{moduleType}")
    @Operation(summary = "Tạo Assessment Topic",
               description = "isAssessment sẽ luôn = true. orderIndex tự động trong nhóm (module, level)")
    public ResponseEntity<CustomApiResponse<TopicDto>> createAssessmentTopic(
            @PathVariable ModuleType moduleType,
            @Valid @RequestBody CreateTopicRequest request) {

        // Bắt buộc isAssessment = true để không bị nhầm lẫn
        request.setIsAssessment(true);

        TopicDto topic = topicService.createTopic(request, moduleType);
        log.info("✅ Created assessment topic '{}' for {}/{}", topic.getName(), moduleType, topic.getLevelRequired());
        return ResponseEntity.ok(CustomApiResponse.success(topic, "Tạo Assessment Topic thành công"));
    }

    // ==================== UPDATE ====================

    /**
     * Cập nhật Assessment Topic.
     * PUT /api/admin/level-assessment/topics/{topicId}
     */
    @PutMapping("/topics/{topicId}")
    @Operation(summary = "Cập nhật Assessment Topic")
    public ResponseEntity<CustomApiResponse<TopicDto>> updateAssessmentTopic(
            @PathVariable Long topicId,
            @Valid @RequestBody UpdateTopicRequest request) {

        // Đảm bảo không thể chuyển assessment topic thành learning topic qua endpoint này
        request.setIsAssessment(true);

        TopicDto topic = topicService.updateTopic(topicId, request);
        log.info("✅ Updated assessment topic ID: {}", topicId);
        return ResponseEntity.ok(CustomApiResponse.success(topic, "Cập nhật Assessment Topic thành công"));
    }

    // ==================== DELETE ====================

    /**
     * Xóa Assessment Topic (và tất cả Lesson/Question bên trong).
     * DELETE /api/admin/level-assessment/topics/{topicId}
     */
    @DeleteMapping("/topics/{topicId}")
    @Operation(summary = "Xóa Assessment Topic",
               description = "Xóa topic và tự động re-order các topic assessment khác trong cùng (module, level)")
    public ResponseEntity<CustomApiResponse<String>> deleteAssessmentTopic(@PathVariable Long topicId) {
        topicService.deleteTopic(topicId);
        log.info("🗑️ Deleted assessment topic ID: {}", topicId);
        return ResponseEntity.ok(CustomApiResponse.success("Đã xóa Assessment Topic", "Thành công"));
    }

    // ==================== TOGGLE STATUS ====================

    /**
     * Bật/tắt Assessment Topic.
     * PATCH /api/admin/level-assessment/topics/{topicId}/toggle
     */
    @PatchMapping("/topics/{topicId}/toggle")
    @Operation(summary = "Toggle trạng thái Assessment Topic")
    public ResponseEntity<CustomApiResponse<TopicDto>> toggleAssessmentTopicStatus(@PathVariable Long topicId) {
        TopicDto topic = topicService.toggleStatus(topicId);
        String status = Boolean.TRUE.equals(topic.getIsActive()) ? "Kích hoạt" : "Vô hiệu hóa";
        return ResponseEntity.ok(CustomApiResponse.success(topic, "Đã " + status + " Assessment Topic thành công"));
    }

    // ==================== FIX ORDER ====================

    /**
     * Chuẩn hóa lại orderIndex của Assessment Topics trong một module.
     * POST /api/admin/level-assessment/topics/{moduleType}/fix-index
     */
    @PostMapping("/topics/{moduleType}/fix-index")
    @Operation(summary = "Fix Order Indexes cho Assessment Topics")
    public ResponseEntity<CustomApiResponse<String>> fixAssessmentOrderIndexes(@PathVariable ModuleType moduleType) {
        topicService.fixOrderIndexes(moduleType);
        return ResponseEntity.ok(CustomApiResponse.success("Đã chuẩn hóa thứ tự Assessment Topics", "Thành công"));
    }
}
