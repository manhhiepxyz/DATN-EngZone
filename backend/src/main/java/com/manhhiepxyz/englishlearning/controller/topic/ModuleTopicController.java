package com.manhhiepxyz.englishlearning.controller.topic;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.PaginatedResponse;
import com.manhhiepxyz.englishlearning.dto.topic.TopicDto;
import com.manhhiepxyz.englishlearning.dto.topic.request.CreateTopicRequest;
import com.manhhiepxyz.englishlearning.dto.topic.request.UpdateTopicRequest;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.UserRole;
import com.manhhiepxyz.englishlearning.service.topic.TeacherAssignmentService;
import com.manhhiepxyz.englishlearning.service.topic.TopicService;
import com.manhhiepxyz.englishlearning.service.user.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/topics")
@RequiredArgsConstructor
@Tag(name = "Topic Management", description = "Admin & Teacher manage Topics")
@Slf4j
public class ModuleTopicController {

    private final TopicService topicService;
    private final TeacherAssignmentService assignmentService;
    private final UserService userService;

    // ==================== READ (ADMIN & TEACHER) ====================

    /**
     * ✅ Get all topics by module
     * ADMIN: Can see all topics
     * TEACHER: Can see all topics (read-only for teachers)
     */
    @GetMapping("/{moduleType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get all topics by module", description = "Both Admin and Teacher can view all topics")
    public ResponseEntity<CustomApiResponse<PaginatedResponse<TopicDto>>> getTopicsByModule(
            @PathVariable ModuleType moduleType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "orderIndex") String sort) {

        try {
            User currentUser = userService.getCurrentUser();

            log.info("📄 {} requesting topics: module={}, page={}, size={}",
                    currentUser.getRole(), moduleType, page, size);

            PaginatedResponse<TopicDto> response;

            // ✅ Role-based filtering using existing services
            if (currentUser.getRole() == UserRole.ADMIN) {
                // Admin sees ALL topics via TopicService
                response = topicService.getAllTopics(moduleType, page, size, sort);
                log.info("✅ Admin: loaded {} topics (all)", response.getTotalElements());

            } else if (currentUser.getRole() == UserRole.TEACHER) {
                // Teacher sees ONLY ASSIGNED topics via TeacherAssignmentService
                response = assignmentService.getAssignedTopicsWithPagination(
                        currentUser.getId(),
                        moduleType,
                        page,
                        size);
                log.info("✅ Teacher: loaded {} assigned topics", response.getTotalElements());

            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(CustomApiResponse.error(403, "Không có quyền truy cập"));
            }

            return ResponseEntity.ok(CustomApiResponse.success(
                    response,
                    "Lấy danh sách chủ đề thành công"));

        } catch (Exception e) {
            log.error("❌ Error loading topics: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CustomApiResponse.error(500, "Lỗi: " + e.getMessage()));
        }
    }

    /**
     * ✅ Get topic by ID
     */
    @GetMapping("/detail/{topicId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Get topic details by ID")
    public ResponseEntity<CustomApiResponse<TopicDto>> getTopicById(@PathVariable Long topicId) {
        try {
            User currentUser = userService.getCurrentUser();

            // Check permission for teachers
            if (currentUser.getRole() == UserRole.TEACHER) {
                boolean hasAccess = assignmentService.isTeacherAssignedToTopic(
                        currentUser.getId(), topicId);

                if (!hasAccess) {
                    log.warn("⚠️ Teacher {} has no access to topic {}",
                            currentUser.getUsername(), topicId);
                    return ResponseEntity.status(403)
                            .body(CustomApiResponse.error(403, "You don't have access to this topic"));
                }
            }

            TopicDto topic = topicService.getTopicById(topicId);
            return ResponseEntity.ok(CustomApiResponse.success(topic, "Success"));

        } catch (Exception e) {
            log.error("❌ Error getting topic: {}", e.getMessage(), e);
            return ResponseEntity.status(500)
                    .body(CustomApiResponse.error(500, "Error: " + e.getMessage()));
        }
    }

    // ==================== WRITE (ADMIN ONLY) ====================

    /**
     * ✅ Create topic - ADMIN ONLY
     */
    @PostMapping("/{moduleType}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create Topic (ADMIN ONLY)", description = "Only Admin can create topics")
    public ResponseEntity<CustomApiResponse<TopicDto>> createTopic(
            @PathVariable ModuleType moduleType,
            @Valid @RequestBody CreateTopicRequest request) {

        TopicDto topic = topicService.createTopic(request, moduleType);
        return ResponseEntity.ok(CustomApiResponse.success(topic, "Tạo topic thành công"));
    }

    /**
     * ✅ Update topic - ADMIN ONLY
     */
    @PutMapping("/{topicId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update Topic (ADMIN ONLY)", description = "Only Admin can update topics")
    public ResponseEntity<CustomApiResponse<TopicDto>> updateTopic(
            @PathVariable Long topicId,
            @Valid @RequestBody UpdateTopicRequest request) {

        TopicDto topic = topicService.updateTopic(topicId, request);

        return ResponseEntity.ok(CustomApiResponse.success(
                topic,
                "Cập nhật thông tin topic thành công"));
    }

    /**
     * ✅ Delete topic - ADMIN ONLY
     */
    @DeleteMapping("/{topicId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete Topic (ADMIN ONLY)", description = "Only Admin can delete topics")
    public ResponseEntity<CustomApiResponse<String>> deleteTopic(@PathVariable Long topicId) {
        topicService.deleteTopic(topicId);
        return ResponseEntity.ok(CustomApiResponse.success("Đã xóa topic và sắp xếp lại danh sách", "Thành công"));
    }

    /**
     * ✅ Toggle status - ADMIN ONLY
     */
    @PatchMapping("/{topicId}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle Status (ADMIN ONLY)", description = "Only Admin can toggle topic status")
    public ResponseEntity<CustomApiResponse<TopicDto>> toggleStatus(@PathVariable Long topicId) {
        TopicDto topic = topicService.toggleStatus(topicId);
        String status = Boolean.TRUE.equals(topic.getIsActive()) ? "Kích hoạt" : "Vô hiệu hóa";
        return ResponseEntity.ok(CustomApiResponse.success(topic, "Đã " + status + " topic thành công"));
    }

    /**
     * ✅ Fix order indexes - ADMIN ONLY
     */
    @PostMapping("/{moduleType}/fix-index")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Fix Order Indexes (ADMIN ONLY)", description = "Only Admin can fix order indexes")
    public ResponseEntity<CustomApiResponse<String>> fixOrderIndexes(@PathVariable ModuleType moduleType) {
        topicService.fixOrderIndexes(moduleType);
        return ResponseEntity.ok(CustomApiResponse.success("Đã chuẩn hóa thứ tự topic", "Thành công"));
    }
}
