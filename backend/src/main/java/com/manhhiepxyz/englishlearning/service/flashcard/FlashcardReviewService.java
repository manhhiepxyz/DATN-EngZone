package com.manhhiepxyz.englishlearning.service.flashcard;

import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardDueResponseDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardReviewItemDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardReviewResultDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardReviewSummaryDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.request.CreateNotebookItemRequest;
import com.manhhiepxyz.englishlearning.entity.flashcard.FlashcardTopic;
import com.manhhiepxyz.englishlearning.entity.flashcard.UserFlashcardProgress;
import com.manhhiepxyz.englishlearning.entity.flashcard.VocabularyNotebookItem;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.FlashcardDifficulty;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.flashcard.UserFlashcardProgressRepository;
import com.manhhiepxyz.englishlearning.repository.flashcard.VocabularyNotebookItemRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FlashcardReviewService {

    private final VocabularyNotebookItemRepository notebookItemRepository;
    private final UserFlashcardProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final FlashcardTopicService flashcardTopicService;

    @Transactional
    public FlashcardReviewItemDto addNotebookItem(Long userId, CreateNotebookItemRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        FlashcardTopic topic = flashcardTopicService.resolveOwnedTopic(userId, request.getTopicId());

        VocabularyNotebookItem item = VocabularyNotebookItem.builder()
                .user(user)
                .topic(topic)
                .englishWord(request.getEnglishWord().trim())
                .vietnameseMeaning(request.getVietnameseMeaning().trim())
                .pronunciation(request.getPronunciation())
                .exampleSentence(request.getExampleSentence())
                .isActive(true)
                .build();

        VocabularyNotebookItem saved = notebookItemRepository.save(item);

        return FlashcardReviewItemDto.builder()
                .notebookItemId(saved.getId())
                .topicId(topic != null ? topic.getId() : null)
                .topicName(topic != null ? topic.getName() : null)
                .englishWord(saved.getEnglishWord())
                .vietnameseMeaning(saved.getVietnameseMeaning())
                .pronunciation(saved.getPronunciation())
                .exampleSentence(saved.getExampleSentence())
                .isStarred(false)
                .memoryLevel(0)
                .nextReviewDate(LocalDateTime.now())
                .build();
    }

    @Transactional(readOnly = true)
    public List<FlashcardReviewItemDto> getStudyCards(Long userId, Integer limit, Long topicId, String mode, String order) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int safeLimit = limit == null ? 20 : Math.max(1, Math.min(limit, 100));
        StudyMode studyMode = parseStudyMode(mode);
        StudyOrder studyOrder = parseStudyOrder(order);

        LocalDateTime now = LocalDateTime.now();
        List<VocabularyNotebookItem> allItems = loadNotebookItems(user.getId(), topicId);
        Map<Long, UserFlashcardProgress> progressMap = buildProgressMap(user.getId(), allItems);

        Comparator<VocabularyNotebookItem> comparator = switch (studyOrder) {
            case ALPHA -> Comparator
                    .comparing((VocabularyNotebookItem item) -> item.getEnglishWord() == null ? "" : item.getEnglishWord(),
                            String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(VocabularyNotebookItem::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            case ZA -> Comparator
                    .comparing((VocabularyNotebookItem item) -> item.getEnglishWord() == null ? "" : item.getEnglishWord(),
                            String.CASE_INSENSITIVE_ORDER)
                    .reversed()
                    .thenComparing(VocabularyNotebookItem::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
            case RECENT -> Comparator
                    .comparing(VocabularyNotebookItem::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(VocabularyNotebookItem::getId, Comparator.nullsLast(Comparator.reverseOrder()));
            case OLDEST -> Comparator
                    .comparing(VocabularyNotebookItem::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(VocabularyNotebookItem::getId, Comparator.nullsLast(Comparator.naturalOrder()));
        };

        return allItems.stream()
                .filter(item -> includeInStudyMode(studyMode, progressMap.get(item.getId())))
                .sorted(comparator)
                .limit(safeLimit)
                .map(item -> toReviewItem(item, progressMap.get(item.getId()), now))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FlashcardReviewItemDto> getNotebookItems(Long userId, Long topicId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDateTime now = LocalDateTime.now();
        List<VocabularyNotebookItem> items = loadNotebookItems(user.getId(), topicId);
        Map<Long, UserFlashcardProgress> progressMap = buildProgressMap(user.getId(), items);

        return items.stream()
                .map(item -> toReviewItem(item, progressMap.get(item.getId()), now))
                .toList();
    }

    @Transactional(readOnly = true)
    public FlashcardDueResponseDto getDueCards(Long userId, Integer limit, Long topicId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int safeLimit = limit == null ? 20 : Math.max(1, Math.min(limit, 100));
        LocalDateTime now = LocalDateTime.now();
        FlashcardTopic topic = flashcardTopicService.resolveOwnedTopic(user.getId(), topicId);

        List<VocabularyNotebookItem> allItems = loadNotebookItems(user.getId(), topicId);

        if (allItems.isEmpty()) {
            return FlashcardDueResponseDto.builder()
                    .hasCards(false)
                    .message(topic != null
                            ? "Chủ đề này chưa có từ vựng nào để ôn tập."
                            : "Bạn chưa có từ vựng nào trong sổ tay để ôn tập.")
                    .dueCount(0)
                    .nextReviewAt(null)
                    .cards(List.of())
                    .build();
        }

        Map<Long, UserFlashcardProgress> progressMap = buildProgressMap(user.getId(), allItems);

        List<VocabularyNotebookItem> dueItems = allItems.stream()
                .filter(item -> isDue(progressMap.get(item.getId()), now))
                .sorted(Comparator.comparing(item -> dueAt(progressMap.get(item.getId()))))
                .toList();

        if (dueItems.isEmpty()) {
            LocalDateTime nextReviewAt = allItems.stream()
                    .map(item -> progressMap.get(item.getId()))
                    .filter(p -> p != null && p.getNextReviewDate() != null)
                    .map(UserFlashcardProgress::getNextReviewDate)
                    .filter(d -> d.isAfter(now))
                    .min(LocalDateTime::compareTo)
                    .orElse(null);

            return FlashcardDueResponseDto.builder()
                    .hasCards(false)
                    .message("Tuyệt vời! Bạn đã ôn hết từ vựng cho hôm nay. Hãy quay lại vào ngày mai!")
                    .dueCount(0)
                    .nextReviewAt(nextReviewAt)
                    .cards(List.of())
                    .build();
        }

        List<FlashcardReviewItemDto> cards = dueItems.stream()
                .limit(safeLimit)
                .map(item -> toReviewItem(item, progressMap.get(item.getId()), now))
                .toList();

        return FlashcardDueResponseDto.builder()
                .hasCards(true)
                .message("Lấy danh sách thẻ ôn tập thành công")
                .dueCount(dueItems.size())
                .nextReviewAt(now)
                .cards(cards)
                .build();
    }

    @Transactional
    public FlashcardReviewResultDto rateCard(Long userId, Long notebookItemId, FlashcardDifficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Mức độ ghi nhớ không hợp lệ");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        VocabularyNotebookItem item = notebookItemRepository.findByIdAndIsActiveTrue(notebookItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard not found"));

        UserFlashcardProgress progress = progressRepository.findByUserIdAndNotebookItemId(userId, notebookItemId)
                .orElseGet(() -> UserFlashcardProgress.builder()
                        .user(user)
                        .notebookItem(item)
                        .nextReviewDate(LocalDateTime.now())
                        .build());

        LocalDateTime now = LocalDateTime.now();
        SrsUpdate update = applySrs(progress, difficulty, now);
        progress.setLastReviewedAt(now);
        progressRepository.save(progress);

        return FlashcardReviewResultDto.builder()
                .notebookItemId(notebookItemId)
                .memoryLevel(progress.getMemoryLevel())
                .repetition(progress.getRepetition())
                .intervalDays(progress.getIntervalDays())
                .easeFactor(progress.getEaseFactor())
                .nextReviewDate(progress.getNextReviewDate())
                .shouldRepeatInSession(update.shouldRepeatInSession)
                .message(update.message)
                .build();
    }

    @Transactional
    public FlashcardReviewItemDto setStarred(Long userId, Long notebookItemId, Boolean starred) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        VocabularyNotebookItem item = notebookItemRepository.findByIdAndIsActiveTrue(notebookItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard not found"));

        LocalDateTime now = LocalDateTime.now();
        UserFlashcardProgress progress = progressRepository.findByUserIdAndNotebookItemId(userId, notebookItemId)
                .orElseGet(() -> UserFlashcardProgress.builder()
                        .user(user)
                        .notebookItem(item)
                        .nextReviewDate(now)
                        .build());

        boolean nextStarred = starred != null ? starred : !Boolean.TRUE.equals(progress.getIsStarred());
        progress.setIsStarred(nextStarred);
        if (progress.getNextReviewDate() == null) {
            progress.setNextReviewDate(now);
        }

        UserFlashcardProgress savedProgress = progressRepository.save(progress);
        return toReviewItem(item, savedProgress, now);
    }

    @Transactional(readOnly = true)
    public FlashcardReviewSummaryDto getSummary(Long userId, Long topicId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<VocabularyNotebookItem> allItems = loadNotebookItems(user.getId(), topicId);
        Map<Long, UserFlashcardProgress> progressMap = buildProgressMap(user.getId(), allItems);

        LocalDateTime now = LocalDateTime.now();
        long dueCount = allItems.stream()
                .filter(item -> isDue(progressMap.get(item.getId()), now))
                .count();

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        long reviewedToday = progressMap.values().stream()
                .filter(progress -> progress.getLastReviewedAt() != null)
                .filter(progress -> !progress.getLastReviewedAt().isBefore(startOfDay))
                .filter(progress -> progress.getLastReviewedAt().isBefore(endOfDay))
                .count();

        return FlashcardReviewSummaryDto.builder()
                .totalNotebookCards(allItems.size())
                .dueCards(dueCount)
                .reviewedToday(reviewedToday)
                .completedForToday(dueCount == 0)
                .build();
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
        LocalDateTime next = progress.getNextReviewDate();
        return next == null || !next.isAfter(now);
    }

    private LocalDateTime dueAt(UserFlashcardProgress progress) {
        return Optional.ofNullable(progress)
                .map(UserFlashcardProgress::getNextReviewDate)
                .orElse(LocalDateTime.MIN);
    }

    private FlashcardReviewItemDto toReviewItem(VocabularyNotebookItem item, UserFlashcardProgress progress, LocalDateTime now) {
        return FlashcardReviewItemDto.builder()
                .notebookItemId(item.getId())
                .topicId(item.getTopic() != null ? item.getTopic().getId() : null)
                .topicName(item.getTopic() != null ? item.getTopic().getName() : null)
                .englishWord(item.getEnglishWord())
                .vietnameseMeaning(item.getVietnameseMeaning())
                .pronunciation(item.getPronunciation())
                .exampleSentence(item.getExampleSentence())
                .isStarred(progress != null && Boolean.TRUE.equals(progress.getIsStarred()))
                .memoryLevel(progress != null ? progress.getMemoryLevel() : 0)
                .nextReviewDate(progress != null ? progress.getNextReviewDate() : now)
                .build();
    }

    private boolean includeInStudyMode(StudyMode mode, UserFlashcardProgress progress) {
        int memoryLevel = progress == null ? 0 : safeInt(progress.getMemoryLevel());
        return switch (mode) {
            case ALL -> true;
            case STARRED -> progress != null && Boolean.TRUE.equals(progress.getIsStarred());
            case NEW -> progress == null || safeInt(progress.getTotalReviews()) == 0;
            case HARD -> memoryLevel <= 1;
            case MEDIUM -> memoryLevel >= 2 && memoryLevel <= 4;
            case EASY -> memoryLevel >= 5;
        };
    }

    private StudyMode parseStudyMode(String mode) {
        if (mode == null || mode.isBlank()) {
            return StudyMode.ALL;
        }
        return switch (mode.trim().toLowerCase()) {
            case "starred" -> StudyMode.STARRED;
            case "new" -> StudyMode.NEW;
            case "hard" -> StudyMode.HARD;
            case "medium" -> StudyMode.MEDIUM;
            case "easy" -> StudyMode.EASY;
            default -> StudyMode.ALL;
        };
    }

    private StudyOrder parseStudyOrder(String order) {
        if (order == null || order.isBlank()) {
            return StudyOrder.RECENT;
        }
        return switch (order.trim().toLowerCase()) {
            case "alpha" -> StudyOrder.ALPHA;
            case "za" -> StudyOrder.ZA;
            case "oldest" -> StudyOrder.OLDEST;
            default -> StudyOrder.RECENT;
        };
    }

    private SrsUpdate applySrs(UserFlashcardProgress progress, FlashcardDifficulty difficulty, LocalDateTime now) {
        int currentMemory = safeInt(progress.getMemoryLevel());
        int repetition = safeInt(progress.getRepetition());
        int interval = safeInt(progress.getIntervalDays());
        double ease = progress.getEaseFactor() != null ? progress.getEaseFactor() : 2.5;

        progress.setTotalReviews(safeInt(progress.getTotalReviews()) + 1);

        return switch (difficulty) {
            case HARD -> {
                progress.setHardReviews(safeInt(progress.getHardReviews()) + 1);
                progress.setMemoryLevel(Math.max(0, currentMemory - 1));
                progress.setRepetition(0);
                progress.setIntervalDays(0);
                progress.setEaseFactor(Math.max(1.3, ease - 0.2));
                progress.setNextReviewDate(now);
                yield new SrsUpdate(true, "Đã ghi nhận mức Khó. Thẻ sẽ quay lại trong phiên ôn tập hiện tại.");
            }
            case MEDIUM -> {
                int newRepetition = repetition + 1;
                int newInterval = newRepetition == 1 ? 1 : Math.max(2, (int) Math.round(interval * 1.6 + 1));

                progress.setMemoryLevel(Math.min(10, currentMemory + 1));
                progress.setRepetition(newRepetition);
                progress.setIntervalDays(newInterval);
                progress.setEaseFactor(Math.min(3.0, ease + 0.05));
                progress.setNextReviewDate(now.plusDays(newInterval));
                yield new SrsUpdate(false, "Đã ghi nhận mức Vừa. Hệ thống đã lên lịch ôn tiếp theo.");
            }
            case EASY -> {
                int newRepetition = repetition + 1;
                double newEase = Math.min(3.0, ease + 0.15);
                int baseInterval = newRepetition == 1 ? 2 : Math.max(3, (int) Math.round(interval * newEase + 1));

                progress.setMemoryLevel(Math.min(10, currentMemory + 2));
                progress.setRepetition(newRepetition);
                progress.setIntervalDays(baseInterval);
                progress.setEaseFactor(newEase);
                progress.setNextReviewDate(now.plusDays(baseInterval));
                yield new SrsUpdate(false, "Đã ghi nhận mức Dễ. Thẻ sẽ được giãn lịch ôn xa hơn.");
            }
        };
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private List<VocabularyNotebookItem> loadNotebookItems(Long userId, Long topicId) {
        if (topicId == null) {
            return notebookItemRepository.findAvailableItems(userId);
        }

        flashcardTopicService.getOwnedTopic(userId, topicId);
        return notebookItemRepository.findAvailableItemsByTopic(userId, topicId);
    }

    private record SrsUpdate(boolean shouldRepeatInSession, String message) {
    }

    private enum StudyMode {
        ALL,
        STARRED,
        NEW,
        HARD,
        MEDIUM,
        EASY
    }

    private enum StudyOrder {
        ALPHA,
        ZA,
        RECENT,
        OLDEST
    }
}
