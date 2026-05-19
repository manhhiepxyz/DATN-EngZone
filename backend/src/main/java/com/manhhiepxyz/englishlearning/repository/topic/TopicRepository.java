package com.manhhiepxyz.englishlearning.repository.topic;

import com.manhhiepxyz.englishlearning.entity.topic.Topic;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

        // ==================== BASIC QUERIES ====================

        /** Find all active topics */
        List<Topic> findByIsActiveTrueOrderByModuleTypeAscOrderIndexAsc();

        Page<Topic> findByModuleTypeAndIsAssessmentFalse(ModuleType moduleType, Pageable pageable);

        List<Topic> findByModuleType(ModuleType moduleType);

        Page<Topic> findByModuleTypeAndIsActiveTrueAndIsAssessmentFalse(ModuleType moduleType, Pageable pageable);

        /** Find topic by ID and module type */
        Optional<Topic> findByIdAndModuleType(Long id, ModuleType moduleType);

        // Tìm danh sách topic theo module (chỉ active, chỉ learning - không phải assessment)
        List<Topic> findByModuleTypeAndIsActiveTrueAndIsAssessmentFalseOrderByOrderIndexAsc(ModuleType moduleType);

        // Tìm cho User học: lọc theo module + isActive + isAssessment=false
        List<Topic> findByModuleTypeAndIsActiveAndIsAssessmentFalseOrderByOrderIndexAsc(ModuleType moduleType, boolean isActive);

        // Lấy danh sách để re-index (sắp xếp lại) - theo module + isAssessment
        List<Topic> findByModuleTypeAndIsAssessmentOrderByOrderIndexAsc(ModuleType moduleType, boolean isAssessment);

        // Check trùng tên (trong phạm vi 1 module)
        boolean existsByNameAndModuleType(String name, ModuleType moduleType);

        @Query("SELECT MAX(t.orderIndex) FROM Topic t WHERE t.id = :topicId")
        Integer findMaxOrderIndexByTopicId(@Param("topicId") Long topicId);

        @Query("SELECT MAX(t.orderIndex) FROM Topic t WHERE t.moduleType = :moduleType")
        Integer findMaxOrderIndexByModuleType(@Param("moduleType") ModuleType moduleType);

        /**
         * Lấy max orderIndex trong cùng nhóm (moduleType, levelRequired, isAssessment).
         * Dùng khi tạo Topic mới để gán orderIndex tự động trong phạm vi level.
         * Ví dụ: GRAMMAR + A1 + false -> topic học tập A1 có index bao nhiêu rồi.
         */
        @Query("SELECT MAX(t.orderIndex) FROM Topic t " +
                        "WHERE t.moduleType = :moduleType " +
                        "AND t.levelRequired = :levelRequired " +
                        "AND t.isAssessment = :isAssessment")
        Integer findMaxOrderIndexByGroup(
                        @Param("moduleType") ModuleType moduleType,
                        @Param("levelRequired") EnglishLevel levelRequired,
                        @Param("isAssessment") Boolean isAssessment);

        /**
         * Tìm topic Assessment theo module + level (dùng flag isAssessment=true thay vì description).
         * Lấy tất cả topic assessment (có thể có nhiều), sắp theo orderIndex.
         */
        @Query("SELECT t.id FROM Topic t " +
                        "WHERE t.moduleType = :moduleType " +
                        "AND t.levelRequired = :levelRequired " +
                        "AND t.isAssessment = true " +
                        "AND t.isActive = true " +
                        "ORDER BY t.orderIndex ASC")
        List<Long> findAssessmentTopicIdsByModuleTypeAndLevelRequired(
                        @Param("moduleType") ModuleType moduleType,
                        @Param("levelRequired") EnglishLevel levelRequired);

        // ==================== LEVEL-BASED QUERIES ====================

        /** Find topics accessible for a specific English level */
        @Query("SELECT t FROM Topic t WHERE t.moduleType = :moduleType " +
                        "AND t.isActive = true " +
                        "AND t.isAssessment = false " +
                        "AND t.levelRequired <= :userLevel " +
                        "ORDER BY t.levelRequired ASC, t.orderIndex ASC")
        List<Topic> findAccessibleTopicsForLevel(
                        @Param("moduleType") ModuleType moduleType,
                        @Param("userLevel") EnglishLevel userLevel);

        // ==================== TEACHER QUERIES ====================

        /** Find all topics managed by a specific teacher */
        @Query("SELECT DISTINCT t FROM Topic t " +
                        "JOIN TeacherTopicAssignment tta ON tta.topic.id = t.id " +
                        "WHERE tta.teacher.id = :teacherId " +
                        "AND tta.isActive = true " +
                        "AND t.isActive = true " +
                        "AND t.isAssessment = false " +
                        "ORDER BY t.moduleType, t.levelRequired, t.orderIndex")
        List<Topic> findTopicsByTeacherId(@Param("teacherId") Long teacherId);

        /** Find topics by teacher and module type */
        @Query("SELECT DISTINCT t FROM Topic t " +
                        "JOIN TeacherTopicAssignment tta ON tta.topic.id = t.id " +
                        "WHERE tta.teacher.id = :teacherId " +
                        "AND t.moduleType = :moduleType " +
                        "AND tta.isActive = true " +
                        "AND t.isActive = true " +
                        "AND t.isAssessment = false " +
                        "ORDER BY t.levelRequired, t.orderIndex")
        List<Topic> findTopicsByTeacherIdAndModuleType(
                        @Param("teacherId") Long teacherId,
                        @Param("moduleType") ModuleType moduleType);

        /** Check if teacher has access to a specific topic */
        @Query("SELECT COUNT(tta) > 0 FROM TeacherTopicAssignment tta " +
                        "WHERE tta.teacher.id = :teacherId " +
                        "AND tta.topic.id = :topicId " +
                        "AND tta.isActive = true")
        boolean isTeacherAssignedToTopic(
                        @Param("teacherId") Long teacherId,
                        @Param("topicId") Long topicId);

        // ==================== STATISTICS ====================

        /** Count learning topics by module type */
        long countByModuleTypeAndIsActiveTrueAndIsAssessmentFalse(ModuleType moduleType);

        /** Count all active topics */
        long countByIsActiveTrue();

        @Query("SELECT " +
                        "(SELECT COUNT(gl) FROM GrammarLesson gl WHERE gl.topic.id = :topicId) + " +
                        "(SELECT COUNT(rl) FROM ReadingLesson rl WHERE rl.topic.id = :topicId) + " +
                        "(SELECT COUNT(ll) FROM ListeningLesson ll WHERE ll.topic.id = :topicId)")
        long countLessonsById(@Param("topicId") Long topicId);

        // ==================== ADMIN QUERIES ====================

        /** Find all topics including inactive ones (for admin) */
        List<Topic> findAllByOrderByModuleTypeAscOrderIndexAsc();

        /**
         * Dịch chuyển orderIndex sau khi xóa - chỉ tác động trong cùng nhóm (moduleType, levelRequired, isAssessment).
         * Nhờ vậy xóa topic A1 không ảnh hưởng đến thứ tự topic A2.
         */
        @Modifying
        @Query("UPDATE Topic t SET t.orderIndex = t.orderIndex - 1 " +
                        "WHERE t.moduleType = :moduleType " +
                        "AND t.levelRequired = :levelRequired " +
                        "AND t.isAssessment = :isAssessment " +
                        "AND t.orderIndex > :deletedOrderIndex")
        int shiftOrderAfterDelete(
                        @Param("moduleType") ModuleType moduleType,
                        @Param("levelRequired") EnglishLevel levelRequired,
                        @Param("isAssessment") Boolean isAssessment,
                        @Param("deletedOrderIndex") Integer deletedOrderIndex);

        /**
         * Query danh sách topic không phải assessment (học tập bình thường) theo module.
         * Dùng cho admin xem và quản lý nội dung học tập.
         */
        List<Topic> findByModuleTypeAndIsAssessmentFalseOrderByLevelRequiredAscOrderIndexAsc(ModuleType moduleType);

        /**
         * Query danh sách tất cả topic assessment - cho admin quản lý Level Assessment.
         */
        List<Topic> findByIsAssessmentTrueOrderByModuleTypeAscLevelRequiredAscOrderIndexAsc();

        /**
         * Lấy topic assessment theo module và level.
         */
        List<Topic> findByModuleTypeAndLevelRequiredAndIsAssessmentTrueOrderByOrderIndexAsc(
                        ModuleType moduleType, EnglishLevel levelRequired);

}
