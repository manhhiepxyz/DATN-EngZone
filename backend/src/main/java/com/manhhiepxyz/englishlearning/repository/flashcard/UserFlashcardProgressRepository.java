package com.manhhiepxyz.englishlearning.repository.flashcard;

import com.manhhiepxyz.englishlearning.entity.flashcard.UserFlashcardProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserFlashcardProgressRepository extends JpaRepository<UserFlashcardProgress, Long> {

    Optional<UserFlashcardProgress> findByUserIdAndNotebookItemId(Long userId, Long notebookItemId);

    List<UserFlashcardProgress> findByUserIdAndNotebookItemIdIn(Long userId, List<Long> notebookItemIds);

    long countByUserIdAndLastReviewedAtBetween(Long userId, LocalDateTime from, LocalDateTime to);
}
