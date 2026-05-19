package com.manhhiepxyz.englishlearning.entity.listener;

import com.manhhiepxyz.englishlearning.entity.grammar.GrammarLesson;
import com.manhhiepxyz.englishlearning.entity.question.TaskGroup;
import com.manhhiepxyz.englishlearning.entity.reading.ReadingLesson;
import com.manhhiepxyz.englishlearning.entity.listening.ListeningLesson;
import com.manhhiepxyz.englishlearning.entity.question.Question;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.repository.question.QuestionRepository;
import com.manhhiepxyz.englishlearning.repository.question.TaskGroupRepository;
import com.manhhiepxyz.englishlearning.repository.question.UserQuestionReviewRepository;
import jakarta.persistence.PreRemove;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 🗑️ Entity Listener for Cascade Deleting Questions
 * 
 * ✅ FIXED: Single @PreRemove method handling all lesson types
 */
@Component
@Slf4j
public class QuestionCascadeDeleteListener {
    
    private static QuestionRepository questionRepository;
    private static TaskGroupRepository taskGroupRepository;
    private static UserQuestionReviewRepository userQuestionReviewRepository;
    
    @Autowired
    public void setRepositories(QuestionRepository questionRepo, TaskGroupRepository taskGroupRepo, UserQuestionReviewRepository userReviewRepo) {
        QuestionCascadeDeleteListener.questionRepository = questionRepo;
        QuestionCascadeDeleteListener.taskGroupRepository = taskGroupRepo;
        QuestionCascadeDeleteListener.userQuestionReviewRepository = userReviewRepo;
        log.info("✅ QuestionCascadeDeleteListener initialized with Question, TaskGroup, and UserReview repositories");
    }
    
    // =========================================================================
    // ✅ SINGLE @PreRemove METHOD - Handles all lesson types
    // =========================================================================
    
    /**
     * Single callback for all lesson deletions
     */
    @PreRemove
    public void beforeDelete(Object entity) {
        log.info("🗑️ Cascade deleting questions/taskgroups for entity: {}", entity.getClass().getSimpleName());
        
        if (entity instanceof GrammarLesson) {
            handleGrammarLesson((GrammarLesson) entity);
        } else if (entity instanceof ReadingLesson) {
            handleReadingLesson((ReadingLesson) entity);
        } else if (entity instanceof ListeningLesson) {
            handleListeningLesson((ListeningLesson) entity);
        }
    }
    
    // =========================================================================
    // LESSON TYPE HANDLERS
    // =========================================================================
    
    private void handleGrammarLesson(GrammarLesson lesson) {
        cascadeDeleteResources(ParentType.GRAMMAR, lesson.getId(), "GrammarLesson");
    }
    
    private void handleReadingLesson(ReadingLesson lesson) {
        cascadeDeleteResources(ParentType.READING, lesson.getId(), "ReadingLesson");
    }
    
    private void handleListeningLesson(ListeningLesson lesson) {
        cascadeDeleteResources(ParentType.LISTENING, lesson.getId(), "ListeningLesson");
    }
    
    // =========================================================================
    // CORE DELETION LOGIC
    // =========================================================================
    
    private void cascadeDeleteResources(ParentType parentType, Long parentId, String lessonTypeName) {
        if (questionRepository == null || taskGroupRepository == null) {
            log.error("❌ Repositories not initialized in QuestionCascadeDeleteListener!");
            throw new IllegalStateException("Repositories not initialized");
        }
        
        if (parentId == null) return;

        // 0. Xóa UserQuestionReviews trước để tránh lỗi foreign key constraint
        if (userQuestionReviewRepository != null) {
            userQuestionReviewRepository.deleteAllByParent(parentType, parentId);
            log.info("✅ Cascade deleted UserQuestionReviews for {} id={}", lessonTypeName, parentId);
        }

        // 1. Xóa Questions (Câu hỏi lẻ)
        List<Question> questions = questionRepository
            .findByParentTypeAndParentIdOrderByOrderIndexAsc(parentType, parentId);
        
        if (!questions.isEmpty()) {
            int qCount = questions.size();
            questionRepository.deleteAll(questions);
            log.info("✅ Cascade deleted {} questions for {} id={}", qCount, lessonTypeName, parentId);
        }

        // 2. Xóa TaskGroups (Nhóm câu hỏi)
        // Lưu ý: TaskGroup có CascadeType.ALL cho questions của nó, nên khi xóa TG, Q bên trong sẽ mất theo.
        List<TaskGroup> taskGroups = taskGroupRepository
            .findByParentTypeAndParentIdOrderByOrderIndexAsc(parentType, parentId);
        
        if (!taskGroups.isEmpty()) {
            int tgCount = taskGroups.size();
            taskGroupRepository.deleteAll(taskGroups);
            log.info("✅ Cascade deleted {} task groups for {} id={}", tgCount, lessonTypeName, parentId);
        }
    }
    
    // =========================================================================
    // UTILITY METHODS
    // =========================================================================
    
    public static boolean isInitialized() {
        return questionRepository != null;
    }
    
    public static long countQuestionsForLesson(ParentType parentType, Long parentId) {
        if (questionRepository == null) {
            log.warn("QuestionRepository not initialized");
            return 0;
        }
        return questionRepository.countByParentTypeAndParentId(parentType, parentId);
    }
}
