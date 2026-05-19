package com.manhhiepxyz.englishlearning.repository.flashcard;

import com.manhhiepxyz.englishlearning.entity.flashcard.UserFlashcardTopicSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserFlashcardTopicSubscriptionRepository extends JpaRepository<UserFlashcardTopicSubscription, Long> {
    
    boolean existsByUserIdAndTopicId(Long userId, Long topicId);
    
    Optional<UserFlashcardTopicSubscription> findByUserIdAndTopicId(Long userId, Long topicId);
    
    List<UserFlashcardTopicSubscription> findByUserId(Long userId);

    void deleteByUserIdAndTopicId(Long userId, Long topicId);

    long countByTopicId(Long topicId);
}
