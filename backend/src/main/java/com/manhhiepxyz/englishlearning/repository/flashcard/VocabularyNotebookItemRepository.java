package com.manhhiepxyz.englishlearning.repository.flashcard;

import com.manhhiepxyz.englishlearning.entity.flashcard.VocabularyNotebookItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocabularyNotebookItemRepository extends JpaRepository<VocabularyNotebookItem, Long> {

    @Query("SELECT v FROM VocabularyNotebookItem v WHERE (v.user.id = :userId OR v.user IS NULL) AND v.isActive = true ORDER BY v.createdAt ASC")
    List<VocabularyNotebookItem> findPossibleItems(@Param("userId") Long userId);

    @Query("""
            SELECT v FROM VocabularyNotebookItem v 
            LEFT JOIN UserFlashcardTopicSubscription s ON s.topic = v.topic AND s.user.id = :userId
            WHERE (v.user.id = :userId OR (v.user IS NULL AND s.id IS NOT NULL)) 
            AND v.isActive = true 
            ORDER BY v.createdAt ASC
            """)
    List<VocabularyNotebookItem> findAvailableItems(@Param("userId") Long userId);

    @Query("""
            SELECT v FROM VocabularyNotebookItem v 
            LEFT JOIN UserFlashcardTopicSubscription s ON s.topic = v.topic AND s.user.id = :userId
            WHERE (v.user.id = :userId OR (v.user IS NULL AND s.id IS NOT NULL)) 
            AND v.topic.id = :topicId 
            AND v.isActive = true 
            ORDER BY v.createdAt ASC
            """)
    List<VocabularyNotebookItem> findAvailableItemsByTopic(@Param("userId") Long userId, @Param("topicId") Long topicId);

    Optional<VocabularyNotebookItem> findByIdAndIsActiveTrue(Long id);

    long countByUserIdAndIsActiveTrue(Long userId);

    boolean existsByUserIdAndTopicIdAndEnglishWordIgnoreCaseAndIsActiveTrue(Long userId, Long topicId, String englishWord);

    @Query("""
            select v.englishWord
            from VocabularyNotebookItem v
            where v.user.id = :userId
              and v.topic.id = :topicId
              and v.isActive = true
            """)
    List<String> findActiveEnglishWordsByUserIdAndTopicId(Long userId, Long topicId);
}
