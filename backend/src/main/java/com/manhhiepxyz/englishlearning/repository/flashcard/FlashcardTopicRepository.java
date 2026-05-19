package com.manhhiepxyz.englishlearning.repository.flashcard;

import com.manhhiepxyz.englishlearning.entity.flashcard.FlashcardTopic;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    Optional<FlashcardTopic> findByIdAndUserIsNull(Long id);

    boolean existsByUserIsNullAndLevelAndNameIgnoreCaseAndIsActiveTrue(EnglishLevel level, String name);

    boolean existsByUserIsNullAndLevelAndNameIgnoreCaseAndIsActiveTrueAndIdNot(
            EnglishLevel level, String name, Long id);

    long countByUserIsNullAndLevelAndIsActiveTrue(EnglishLevel level);

    @Query("""
            SELECT t FROM FlashcardTopic t
            WHERE t.user IS NULL
            AND t.level = :level
            AND (:isActive IS NULL OR t.isActive = :isActive)
            AND (:search IS NULL OR :search = ''
                OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<FlashcardTopic> findSystemTopicsAdmin(
            @Param("level") EnglishLevel level,
            @Param("isActive") Boolean isActive,
            @Param("search") String search,
            Pageable pageable);
}
