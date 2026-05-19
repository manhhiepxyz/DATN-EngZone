package com.manhhiepxyz.englishlearning.service.topic;

import com.manhhiepxyz.englishlearning.dto.PaginatedResponse;
import com.manhhiepxyz.englishlearning.dto.topic.TopicDto;
import com.manhhiepxyz.englishlearning.dto.topic.request.CreateTopicRequest;
import com.manhhiepxyz.englishlearning.dto.topic.request.UpdateTopicRequest;
import com.manhhiepxyz.englishlearning.entity.grammar.GrammarLesson;
import com.manhhiepxyz.englishlearning.entity.listening.ListeningLesson;
import com.manhhiepxyz.englishlearning.entity.reading.ReadingLesson;
import com.manhhiepxyz.englishlearning.entity.topic.Topic;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.grammar.GrammarLessonRepository;
import com.manhhiepxyz.englishlearning.repository.listening.ListeningLessonRepository;
import com.manhhiepxyz.englishlearning.repository.question.QuestionRepository;
import com.manhhiepxyz.englishlearning.repository.question.TaskGroupRepository;
import com.manhhiepxyz.englishlearning.repository.reading.ReadingLessonRepository;
import com.manhhiepxyz.englishlearning.repository.topic.TopicRepository;
import com.manhhiepxyz.englishlearning.util.PaginationHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TopicService {

    private final TopicRepository topicRepository;
    private final TeacherAssignmentService assignmentService;
    private final GrammarLessonRepository grammarLessonRepository;
    private final ReadingLessonRepository readingLessonRepository;
    private final ListeningLessonRepository listeningLessonRepository;
    private final QuestionRepository questionRepository;
    private final TaskGroupRepository taskGroupRepository;
    private final com.manhhiepxyz.englishlearning.repository.question.UserQuestionReviewRepository userQuestionReviewRepository;

    // ==================== 0. GET TOPICS ====================

    /**
     * Lấy danh sách topic cho Admin - phân trang, chỉ lấy topic học tập (isAssessment=false).
     */
    @Transactional(readOnly = true)
    public PaginatedResponse<TopicDto> getAllTopics(ModuleType moduleType, int page, int size, String sort) {
        Pageable pageable = PaginationHelper.createPageable(page, size, sort);
        // Chỉ lấy learning topics, không lấy assessment topics
        Page<Topic> topicPage = topicRepository.findByModuleTypeAndIsAssessmentFalse(moduleType, pageable);
        return PaginationHelper.toPaginatedResponse(topicPage, this::mapToDto);
    }

    @Transactional(readOnly = true)
    public List<TopicDto> getTopicsByModule(ModuleType moduleType, boolean isActive) {
        // Chỉ lấy learning topics (isAssessment = false)
        List<Topic> topics = topicRepository
                .findByModuleTypeAndIsActiveAndIsAssessmentFalseOrderByOrderIndexAsc(moduleType, isActive);
        
        return topics.stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TopicDto getTopicById(Long id) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with ID: " + id));
        return mapToDto(topic);
    }

    // ==================== 1. CREATE (AUTO ORDER PER GROUP) ====================

    /**
     * Tạo topic mới. orderIndex được gán tự động trong nhóm (module, level, isAssessment).
     * Ví dụ: GRAMMAR+A1 learning topic sẽ có index riêng, không xung đột với GRAMMAR+A2.
     */
    @Transactional
    public TopicDto createTopic(CreateTopicRequest request, ModuleType moduleType) {
        Topic topic = new Topic();
        topic.setName(request.getName());
        topic.setDescription(request.getDescription());
        topic.setLevelRequired(request.getLevelRequired());
        topic.setModuleType(moduleType);
        topic.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        // isAssessment: mặc định false nếu không truyền
        boolean isAssessment = Boolean.TRUE.equals(request.getIsAssessment());
        topic.setIsAssessment(isAssessment);

        // Tự động tính orderIndex trong nhóm (module, level, isAssessment)
        if (request.getOrderIndex() == null) {
            topic.setOrderIndex(getNextOrderIndex(moduleType, request.getLevelRequired(), isAssessment));
        } else {
            topic.setOrderIndex(request.getOrderIndex());
        }

        Topic savedTopic = topicRepository.save(topic);
        log.info("Created topic '{}' (Module: {}, Level: {}, Assessment: {}, Order: {})",
                savedTopic.getName(), moduleType, savedTopic.getLevelRequired(), isAssessment, savedTopic.getOrderIndex());
        return mapToDto(savedTopic);
    }

    // ==================== 2. UPDATE ====================

    @Transactional
    public TopicDto updateTopic(Long id, UpdateTopicRequest request) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with ID: " + id));

        if (request.getName() != null) topic.setName(request.getName());
        if (request.getDescription() != null) topic.setDescription(request.getDescription());
        if (request.getLevelRequired() != null) topic.setLevelRequired(request.getLevelRequired());
        if (request.getOrderIndex() != null) topic.setOrderIndex(request.getOrderIndex());
        if (request.getIsActive() != null) topic.setIsActive(request.getIsActive());
        if (request.getIsAssessment() != null) topic.setIsAssessment(request.getIsAssessment());

        Topic savedTopic = topicRepository.save(topic);
        return mapToDto(savedTopic);
    }

    // ==================== 3. DELETE (SMART RE-ORDER PER GROUP) ====================

    /**
     * Xóa topic và tự động re-order trong cùng nhóm (module, level, isAssessment).
     * Xóa topic A1 không ảnh hưởng đến thứ tự topic A2.
     */
    @Transactional
    public void deleteTopic(Long id) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));

        ModuleType moduleType = topic.getModuleType();
        EnglishLevel levelRequired = topic.getLevelRequired();
        Boolean isAssessment = Boolean.TRUE.equals(topic.getIsAssessment());
        Integer deletedOrderIndex = topic.getOrderIndex();

        // Dọn dẹp tài nguyên (Question, TaskGroup) trước khi xóa
        cleanupTopicResources(id);

        // Xóa Topic (CascadeType.ALL tự xóa Lessons, TeacherAssignments)
        topicRepository.delete(topic);
        log.info("Deleted topic ID: {} (Module: {}, Level: {}, Index: {})",
                id, moduleType, levelRequired, deletedOrderIndex);

        // Re-order chỉ trong cùng nhóm (module, level, isAssessment)
        if (deletedOrderIndex != null && levelRequired != null) {
            int shiftedCount = topicRepository.shiftOrderAfterDelete(
                    moduleType, levelRequired, isAssessment, deletedOrderIndex);
            log.info("Shifted {} topics' order index in group ({}, {}, assessment={})",
                    shiftedCount, moduleType, levelRequired, isAssessment);
        }
    }

    /**
     * Dọn dẹp tài nguyên phụ thuộc của các bài học trong Topic.
     */
    private void cleanupTopicResources(Long topicId) {
        log.info("🧹 Cleaning up lesson resources for topic ID: {}", topicId);

        List<GrammarLesson> grammarLessons = grammarLessonRepository.findByTopicIdOrderByOrderIndexAsc(topicId);
        for (GrammarLesson lesson : grammarLessons) {
            userQuestionReviewRepository.deleteAllByParent(ParentType.GRAMMAR, lesson.getId());
            questionRepository.deleteAllByParent(ParentType.GRAMMAR, lesson.getId());
            taskGroupRepository.deleteAllByParent(ParentType.GRAMMAR, lesson.getId());
        }

        List<ReadingLesson> readingLessons = readingLessonRepository.findByTopicIdOrderByOrderIndexAsc(topicId);
        for (ReadingLesson lesson : readingLessons) {
            userQuestionReviewRepository.deleteAllByParent(ParentType.READING, lesson.getId());
            questionRepository.deleteAllByParent(ParentType.READING, lesson.getId());
            taskGroupRepository.deleteAllByParent(ParentType.READING, lesson.getId());
        }

        List<ListeningLesson> listeningLessons = listeningLessonRepository.findByTopicIdOrderByOrderIndexAsc(topicId);
        for (ListeningLesson lesson : listeningLessons) {
            userQuestionReviewRepository.deleteAllByParent(ParentType.LISTENING, lesson.getId());
            questionRepository.deleteAllByParent(ParentType.LISTENING, lesson.getId());
            taskGroupRepository.deleteAllByParent(ParentType.LISTENING, lesson.getId());
        }

        log.info("✅ Cleanup completed for topic ID: {}", topicId);
    }

    // ==================== 4. TOGGLE STATUS ====================

    @Transactional
    public TopicDto toggleStatus(Long id) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
        topic.setIsActive(!topic.getIsActive());
        return mapToDto(topicRepository.save(topic));
    }

    // ==================== 5. FIX ORDER ====================

    /**
     * Chuẩn hóa lại thứ tự topics theo từng nhóm (module, level, isAssessment).
     * Gọi riêng cho từng module type.
     */
    @Transactional
    public void fixOrderIndexes(ModuleType moduleType) {
        // Lấy tất cả topics của module (cả learning và assessment) để đánh lại số thứ tự trong từng nhóm
        // Dùng method mới có tham số isAssessment logic (chúng ta sẽ kết hợp 2 danh sách hoặc fetch all)
        List<Topic> allTopics = topicRepository.findAllByOrderByModuleTypeAscOrderIndexAsc()
                .stream().filter(t -> t.getModuleType() == moduleType).toList();

        // Nhóm lại và đánh lại index trong từng nhóm
        record GroupKey(EnglishLevel level, Boolean isAssessment) {}
        var groupCounters = new java.util.HashMap<GroupKey, Integer>();
        int fixedCount = 0;

        for (Topic t : allTopics) {
            GroupKey key = new GroupKey(t.getLevelRequired(), Boolean.TRUE.equals(t.getIsAssessment()));
            int expectedOrder = groupCounters.getOrDefault(key, -1) + 1;
            groupCounters.put(key, expectedOrder);

            if (t.getOrderIndex() == null || t.getOrderIndex() != expectedOrder) {
                t.setOrderIndex(expectedOrder);
                fixedCount++;
            }
        }

        if (fixedCount > 0) {
            topicRepository.saveAll(allTopics);
            log.info("Auto-fixed order for {} topics in module {}", fixedCount, moduleType);
        }
    }

    // ==================== 6. GET NEXT ORDER INDEX (PER GROUP) ====================

    /**
     * Lấy orderIndex tiếp theo trong nhóm (module, level, isAssessment).
     */
    public Integer getNextOrderIndex(ModuleType moduleType, EnglishLevel levelRequired, boolean isAssessment) {
        Integer maxOrder = topicRepository.findMaxOrderIndexByGroup(moduleType, levelRequired, isAssessment);
        return (maxOrder == null) ? 0 : maxOrder + 1;
    }

    /**
     * Backward-compatible: lấy max theo module (dùng cho logic cũ nếu cần).
     */
    public Integer getNextOrderIndex(ModuleType moduleType) {
        Integer maxOrder = topicRepository.findMaxOrderIndexByModuleType(moduleType);
        return (maxOrder == null) ? 0 : maxOrder + 1;
    }

    // ==================== 7. ASSESSMENT TOPIC QUERIES ====================

    /**
     * Lấy danh sách tất cả Assessment Topics cho admin quản lý.
     */
    @Transactional(readOnly = true)
    public List<TopicDto> getAllAssessmentTopics() {
        return topicRepository.findByIsAssessmentTrueOrderByModuleTypeAscLevelRequiredAscOrderIndexAsc()
                .stream().map(this::mapToDto).toList();
    }

    /**
     * Lấy Assessment Topics theo module và level.
     */
    @Transactional(readOnly = true)
    public List<TopicDto> getAssessmentTopicsByModuleAndLevel(ModuleType moduleType, EnglishLevel level) {
        return topicRepository
                .findByModuleTypeAndLevelRequiredAndIsAssessmentTrueOrderByOrderIndexAsc(moduleType, level)
                .stream().map(this::mapToDto).toList();
    }

    // ==================== PRIVATE MAPPER ====================

    public TopicDto mapToDto(Topic topic) {
        long lessonCount = topicRepository.countLessonsById(topic.getId());
        return TopicDto.builder()
                .id(topic.getId())
                .name(topic.getName())
                .description(topic.getDescription())
                .moduleType(topic.getModuleType())
                .levelRequired(topic.getLevelRequired())
                .orderIndex(topic.getOrderIndex())
                .isActive(topic.getIsActive())
                .isAssessment(topic.getIsAssessment())
                .createdAt(topic.getCreatedAt())
                .updatedAt(topic.getUpdatedAt())
                .totalLessons((int) lessonCount)
                .teacherCount(0)
                .build();
    }
}
