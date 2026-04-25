package com.manhhiepxyz.englishlearning.service.flashcard;

import com.manhhiepxyz.englishlearning.dto.flashcard.request.CreateFlashcardTopicRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardTopicDto;
import com.manhhiepxyz.englishlearning.entity.flashcard.FlashcardTopic;
import com.manhhiepxyz.englishlearning.entity.flashcard.UserFlashcardProgress;
import com.manhhiepxyz.englishlearning.entity.flashcard.UserFlashcardTopicSubscription;
import com.manhhiepxyz.englishlearning.entity.flashcard.VocabularyNotebookItem;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.flashcard.FlashcardTopicRepository;
import com.manhhiepxyz.englishlearning.repository.flashcard.UserFlashcardProgressRepository;
import com.manhhiepxyz.englishlearning.repository.flashcard.UserFlashcardTopicSubscriptionRepository;
import com.manhhiepxyz.englishlearning.repository.flashcard.VocabularyNotebookItemRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlashcardTopicService {

    private final FlashcardTopicRepository flashcardTopicRepository;
    private final VocabularyNotebookItemRepository notebookItemRepository;
    private final UserFlashcardProgressRepository progressRepository;
    private final UserFlashcardTopicSubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<FlashcardTopicDto> getTopics(Long userId, String type) {
        List<FlashcardTopic> topics;

        if ("personal".equals(type)) {
            topics = flashcardTopicRepository.findByUserIdAndIsActiveTrueOrderByCreatedAtDesc(userId);
        } else if (type != null && !type.isBlank()) {
            try {
                // Sử dụng fromString để hỗ trợ case-insensitive và trim() để an toàn hơn
                EnglishLevel level = EnglishLevel.fromString(type.trim());
                topics = flashcardTopicRepository.findByLevelAndUserIsNullAndIsActiveTrue(level);
            } catch (Exception e) {
                log.warn("Invalid EnglishLevel requested: {}", type);
                topics = List.of();
            }
        } else {
            topics = flashcardTopicRepository.findAvailableTopics(userId);
        }

        List<Long> subscribedTopicIds = subscriptionRepository.findByUserId(userId).stream()
                .map(s -> s.getTopic().getId())
                .toList();

        List<VocabularyNotebookItem> items = notebookItemRepository.findPossibleItems(userId);
        Map<Long, UserFlashcardProgress> progressMap = buildProgressMap(userId, items);
        LocalDateTime now = LocalDateTime.now();

        Map<Long, long[]> topicStats = new HashMap<>();
        for (VocabularyNotebookItem item : items) {
            if (item.getTopic() == null) {
                continue;
            }

            Long topicId = item.getTopic().getId();
            boolean isSubscribed = item.getTopic().getUser() != null || subscribedTopicIds.contains(topicId);

            long[] stats = topicStats.computeIfAbsent(topicId, key -> new long[3]);
            stats[0] += 1; // total

            if (isSubscribed) {
                UserFlashcardProgress progress = progressMap.get(item.getId());
                if (isDue(progress, now)) {
                    stats[1] += 1; // due
                }
                if (progress != null && progress.getMemoryLevel() != null && progress.getMemoryLevel() >= 5) {
                    stats[2] += 1; // mastered
                }
            }
        }

        return topics.stream()
                .map(topic -> {
                    long[] stats = topicStats.getOrDefault(topic.getId(), new long[3]);
                    return FlashcardTopicDto.builder()
                            .id(topic.getId())
                            .name(topic.getName())
                            .description(topic.getDescription())
                            .level(topic.getLevel())
                            .totalCards(stats[0])
                            .dueCards(stats[1])
                            .masteredCards(stats[2])
                            .isSystem(topic.getUser() == null)
                            .isSubscribed(topic.getUser() != null || subscribedTopicIds.contains(topic.getId()))
                            .createdAt(topic.getCreatedAt())
                            .build();
                })
                .toList();
    }

    @Transactional
    public void subscribe(Long userId, Long topicId) {
        if (subscriptionRepository.existsByUserIdAndTopicId(userId, topicId)) {
            return;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        FlashcardTopic topic = flashcardTopicRepository.findById(topicId)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));

        if (topic.getUser() != null && !topic.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Cannot subscribe to another user's personal topic");
        }

        subscriptionRepository.save(UserFlashcardTopicSubscription.builder()
                .user(user)
                .topic(topic)
                .build());
    }

    @Transactional
    public void unsubscribe(Long userId, Long topicId) {
        subscriptionRepository.deleteByUserIdAndTopicId(userId, topicId);
    }

    @Transactional
    public FlashcardTopicDto createTopic(Long userId, CreateFlashcardTopicRequest request) {
        String topicName = request.getName().trim();
        if (flashcardTopicRepository.existsByUserIdAndNameIgnoreCaseAndIsActiveTrue(userId, topicName)) {
            throw new IllegalArgumentException("Bạn đã có chủ đề này rồi");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FlashcardTopic topic = flashcardTopicRepository.save(FlashcardTopic.builder()
                .user(user)
                .name(topicName)
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .level(request.getLevel())
                .build());

        return FlashcardTopicDto.builder()
                .id(topic.getId())
                .name(topic.getName())
                .description(topic.getDescription())
                .level(topic.getLevel())
                .totalCards(0)
                .dueCards(0)
                .createdAt(topic.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public FlashcardTopic getOwnedTopic(Long userId, Long topicId) {
        return flashcardTopicRepository.findAvailableTopicById(topicId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard topic not found"));
    }

    @Transactional(readOnly = true)
    public FlashcardTopic resolveOwnedTopic(Long userId, Long topicId) {
        if (topicId == null) {
            return null;
        }
        return getOwnedTopic(userId, topicId);
    }

    private Map<Long, UserFlashcardProgress> buildProgressMap(Long userId, List<VocabularyNotebookItem> items) {
        if (items.isEmpty()) {
            return Map.of();
        }

        List<Long> itemIds = items.stream().map(VocabularyNotebookItem::getId).toList();
        List<UserFlashcardProgress> progresses = progressRepository.findByUserIdAndNotebookItemIdIn(userId, itemIds);

        Map<Long, UserFlashcardProgress> result = new HashMap<>();
        for (UserFlashcardProgress progress : progresses) {
            result.put(progress.getNotebookItem().getId(), progress);
        }
        return result;
    }

    private boolean isDue(UserFlashcardProgress progress, LocalDateTime now) {
        if (progress == null) {
            return true;
        }
        return progress.getNextReviewDate() == null || !progress.getNextReviewDate().isAfter(now);
    }
}
