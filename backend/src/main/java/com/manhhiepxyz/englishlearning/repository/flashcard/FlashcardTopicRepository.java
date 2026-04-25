package com.manhhiepxyz.englishlearning.repository.flashcard;

import com.manhhiepxyz.englishlearning.entity.flashcard.FlashcardTopic;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlashcardTopicRepository extends JpaRepository<FlashcardTopic, Long> {

    @Query("SELECT t FROM FlashcardTopic t WHERE (t.user.id = :userId OR t.user IS NULL) AND t.isActive = true ORDER BY t.name ASC")
    List<FlashcardTopic> findAvailableTopics(@Param("userId") Long userId);

    List<FlashcardTopic> findByLevelAndUserIsNullAndIsActiveTrue(EnglishLevel level);

    @Query("SELECT t FROM FlashcardTopic t WHERE t.id = :id AND (t.user.id = :userId OR t.user IS NULL) AND t.isActive = true")
    Optional<FlashcardTopic> findAvailableTopicById(@Param("id") Long id, @Param("userId") Long userId);

    List<FlashcardTopic> findByUserIdAndIsActiveTrueOrderByCreatedAtDesc(Long userId);

    boolean existsByUserIdAndNameIgnoreCaseAndIsActiveTrue(Long userId, String name);
}
