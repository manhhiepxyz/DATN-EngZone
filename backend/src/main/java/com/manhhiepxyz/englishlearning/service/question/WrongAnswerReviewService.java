package com.manhhiepxyz.englishlearning.service.question;

import com.manhhiepxyz.englishlearning.dto.question.helper.QuestionResultDTO;
import com.manhhiepxyz.englishlearning.dto.question.request.QuestionData;
import com.manhhiepxyz.englishlearning.dto.question.request.SubmitAnswerRequest;
import com.manhhiepxyz.englishlearning.dto.question.response.*;
import com.manhhiepxyz.englishlearning.entity.question.Question;
import com.manhhiepxyz.englishlearning.entity.question.UserQuestionReview;
import com.manhhiepxyz.englishlearning.entity.user.UserActivity;
import com.manhhiepxyz.englishlearning.entity.reading.ReadingLesson;
import com.manhhiepxyz.englishlearning.entity.listening.ListeningLesson;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.enums.WrongAnswerReviewStatus;
import com.manhhiepxyz.englishlearning.exception.PremiumRequiredException;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.question.UserQuestionReviewRepository;
import com.manhhiepxyz.englishlearning.repository.reading.ReadingLessonRepository;
import com.manhhiepxyz.englishlearning.repository.listening.ListeningLessonRepository;
import com.manhhiepxyz.englishlearning.service.user.PremiumCheckService;
import com.manhhiepxyz.englishlearning.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class WrongAnswerReviewService {

    private final UserQuestionReviewRepository reviewRepository;
    private final QuestionService questionService;
    private final AnswerValidationService answerValidationService;
    private final UserService userService;
    private final PremiumCheckService premiumCheckService;
    private final ReadingLessonRepository readingLessonRepository;
    private final ListeningLessonRepository listeningLessonRepository;

    @Value("${app.review-wrong-answer-points:2}")
    private int pointsPerResolvedAnswer;

    @Value("${app.review-wrong-answer-free-limit-per-day:3}")
    private int freeReviewDailyLimit;

    @Transactional(readOnly = true)
    public WrongAnswerReviewSessionDto getPendingReviews(Long userId, ModuleType moduleType) {
        List<UserQuestionReview> items = moduleType == null
                ? reviewRepository.findByUser_IdAndStatusOrderByFirstWrongAtAscIdAsc(userId,
                        WrongAnswerReviewStatus.PENDING)
                : reviewRepository.findByUser_IdAndStatusAndModuleTypeOrderByFirstWrongAtAscIdAsc(userId,
                        WrongAnswerReviewStatus.PENDING, moduleType);

        long totalPending = reviewRepository.countByUser_IdAndStatus(userId, WrongAnswerReviewStatus.PENDING);
        long filteredPending = moduleType == null
                ? totalPending
                : reviewRepository.countByUser_IdAndStatusAndModuleType(userId, WrongAnswerReviewStatus.PENDING,
                        moduleType);

        return WrongAnswerReviewSessionDto.builder()
                .moduleFilter(moduleType)
                .totalPending(totalPending)
                .filteredPending(filteredPending)
                .pendingCounts(buildPendingCounts(userId))
                .items(items.stream().map(this::toItemDto).toList())
                .build();
    }

    @Transactional
    public void startSession(Long userId) {
        boolean premiumUser = premiumCheckService.isPremium(userId);
        applyDailyReviewLimit(userId, premiumUser);
    }

    @Transactional(readOnly = true)
    public WrongAnswerReviewSessionDto generatePracticeSession(Long userId, ModuleType moduleType, int limit) {
        boolean premiumUser = premiumCheckService.isPremium(userId);
        checkDailyLimit(userId, premiumUser);

        int fetchSize = limit * 2; // Fetch more to shuffle
        List<UserQuestionReview> pool = reviewRepository.findTopPendingForReview(
                userId, moduleType, PageRequest.of(0, fetchSize));

        // Shuffle and limit
        java.util.Collections.shuffle(pool);
        List<UserQuestionReview> sessionItems = pool.stream().limit(limit).toList();

        long totalPending = reviewRepository.countByUser_IdAndStatus(userId, WrongAnswerReviewStatus.PENDING);

        return WrongAnswerReviewSessionDto.builder()
                .moduleFilter(moduleType)
                .totalPending(totalPending)
                .filteredPending((long) pool.size())
                .pendingCounts(buildPendingCounts(userId))
                .items(sessionItems.stream().map(this::toItemDto).toList())
                .build();
    }

    @Transactional
    public WrongAnswerReviewCheckResponse checkReview(Long userId, Long reviewId, SubmitAnswerRequest answer) {
        UserQuestionReview review = reviewRepository.findByIdAndUser_Id(reviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy câu ôn tập"));

        if (!Objects.equals(review.getQuestion().getId(), answer.getQuestionId())) {
            throw new IllegalArgumentException("Câu trả lời không khớp với câu hỏi cần ôn tập");
        }

        boolean premiumUser = premiumCheckService.isPremium(userId);
        Question question = review.getQuestion();

        QuestionResultDTO result;
        try {
            result = answerValidationService.validateAnswer(question, answer.getSelectedOptions(),
                    answer.getTextAnswer());
        } catch (Exception e) {
            throw new RuntimeException("Không thể kiểm tra câu trả lời: " + e.getMessage(), e);
        }

        boolean wasPending = review.getStatus() == WrongAnswerReviewStatus.PENDING;
        boolean isCorrect = Boolean.TRUE.equals(result.getIsCorrect());
        int pointsEarned = 0;
        LocalDateTime now = LocalDateTime.now();

        review.setReviewAttempts((review.getReviewAttempts() == null ? 0 : review.getReviewAttempts()) + 1);
        review.setLastReviewedAt(now);
        review.setLastUserAnswer(extractUserAnswer(answer));

        if (isCorrect) {
            int currentConsecutive = review.getConsecutiveCorrectCount() == null ? 0
                    : review.getConsecutiveCorrectCount();
            int nextConsecutive = currentConsecutive + 1;
            review.setConsecutiveCorrectCount(nextConsecutive);

            // Goal: Need 2 consecutive correct to resolve
            if (nextConsecutive >= 2) {
                review.setStatus(WrongAnswerReviewStatus.RESOLVED);
                review.setMasteryLevel(2); // Mastered
                review.setResolvedAt(now);
            } else {
                review.setStatus(WrongAnswerReviewStatus.PENDING);
                review.setMasteryLevel(1); // Improving
            }

            if (wasPending && nextConsecutive >= 2) {
                // Only award full points when fully resolved
                pointsEarned = pointsPerResolvedAnswer;
                userService.addPoints(userId, pointsEarned);
            } else if (wasPending && nextConsecutive == 1) {
                // Maybe award half points for improving? Let's keep it simple: 1 point
                pointsEarned = Math.max(1, pointsPerResolvedAnswer / 2);
                userService.addPoints(userId, pointsEarned);
            }
        } else {
            review.setStatus(WrongAnswerReviewStatus.PENDING);
            review.setMasteryLevel(0); // Back to weak
            review.setConsecutiveCorrectCount(0);
            review.setResolvedAt(null);
            review.setLastWrongAt(now);
            review.setWrongCount((review.getWrongCount() == null ? 0 : review.getWrongCount()) + 1);
            if (review.getFirstWrongAt() == null) {
                review.setFirstWrongAt(now);
            }
        }

        UserQuestionReview saved = reviewRepository.save(review);
        long remainingPending = reviewRepository.countByUser_IdAndStatus(userId, WrongAnswerReviewStatus.PENDING);

        return WrongAnswerReviewCheckResponse.builder()
                .item(toItemDto(saved))
                .result(result)
                .resolved(review.getStatus() == WrongAnswerReviewStatus.RESOLVED)
                .pointsEarned(pointsEarned)
                .remainingPending(remainingPending)
                .remainingDailyAttempts(getRemainingAttempts(userId, premiumUser))
                .premiumUser(premiumUser)
                .build();
    }

    private Integer getRemainingAttempts(Long userId, boolean premiumUser) {
        if (premiumUser)
            return null;
        int limit = Math.max(freeReviewDailyLimit, 1);
        UserActivity activity = userService.getUserActivity(userId);
        LocalDate today = LocalDate.now();
        int usedToday = 0;
        if (activity.getWrongAnswerReviewLastDate() != null && today.equals(activity.getWrongAnswerReviewLastDate())) {
            usedToday = activity.getWrongAnswerReviewCountToday() == null ? 0
                    : activity.getWrongAnswerReviewCountToday();
        }
        return Math.max(0, limit - usedToday);
    }

    private void checkDailyLimit(Long userId, boolean premiumUser) {
        if (premiumUser)
            return;
        int limit = Math.max(freeReviewDailyLimit, 1);
        UserActivity activity = userService.getUserActivity(userId);
        LocalDate today = LocalDate.now();
        int usedToday = 0;
        if (activity.getWrongAnswerReviewLastDate() != null && today.equals(activity.getWrongAnswerReviewLastDate())) {
            usedToday = activity.getWrongAnswerReviewCountToday() == null ? 0
                    : activity.getWrongAnswerReviewCountToday();
        }
        if (usedToday >= limit) {
            throw new PremiumRequiredException(String.format(
                    "Ban da dung het %d luot on tap cau sai trong hom nay. Nang cap PREMIUM de su dung khong gioi han.",
                    limit));
        }
    }

    private Integer applyDailyReviewLimit(Long userId, boolean premiumUser) {
        if (premiumUser) {
            return null;
        }

        int effectiveLimit = Math.max(freeReviewDailyLimit, 1);
        UserActivity activity = userService.getUserActivity(userId);
        LocalDate today = LocalDate.now();

        if (activity.getWrongAnswerReviewLastDate() == null
                || !today.equals(activity.getWrongAnswerReviewLastDate())) {
            activity.setWrongAnswerReviewLastDate(today);
            activity.setWrongAnswerReviewCountToday(0);
        }

        int usedToday = activity.getWrongAnswerReviewCountToday() == null
                ? 0
                : activity.getWrongAnswerReviewCountToday();

        if (usedToday >= effectiveLimit) {
            throw new PremiumRequiredException(String.format(
                    "Ban da dung het %d luot on tap cau sai trong hom nay. Nang cap PREMIUM de su dung khong gioi han.",
                    effectiveLimit));
        }

        int nextUsedToday = usedToday + 1;
        activity.setWrongAnswerReviewCountToday(nextUsedToday);
        activity.setWrongAnswerReviewLastDate(today);
        return effectiveLimit - nextUsedToday;
    }

    private WrongAnswerReviewItemDto toItemDto(UserQuestionReview review) {
        QuestionResponseDTO questionDto;
        try {
            questionDto = questionService.convertToDTOsForReview(List.of(review.getQuestion())).stream()
                    .findFirst()
                    .orElseGet(() -> questionService.convertToDTO(review.getQuestion()));
        } catch (Exception e) {
            questionDto = questionService.convertToDTO(review.getQuestion());
        }

        String lessonTitle = null;
        String lessonContent = null;
        String audioUrl = null;
        Integer timeLimit = null;

        try {
            if (review.getParentType() == ParentType.READING || review.getParentType() == ParentType.LISTENING) {
                if (review.getParentType() == ParentType.READING) {
                    var lessonOpt = readingLessonRepository.findById(review.getParentId());
                    if (lessonOpt.isPresent()) {
                        var lesson = lessonOpt.get();
                        lessonTitle = lesson.getTitle();
                        lessonContent = lesson.getContent();
                        timeLimit = lesson.getTimeLimitSeconds();
                    }
                } else if (review.getParentType() == ParentType.LISTENING) {
                    var lessonOpt = listeningLessonRepository.findById(review.getParentId());
                    if (lessonOpt.isPresent()) {
                        var lesson = lessonOpt.get();
                        lessonTitle = lesson.getTitle();
                        lessonContent = lesson.getTranscript();
                        audioUrl = lesson.getAudioUrl();
                        timeLimit = lesson.getTimeLimitSeconds();
                    }
                }
            }
        } catch (Exception e) {
            // Ignore lesson fetch errors
        }

        return WrongAnswerReviewItemDto.builder()
                .reviewId(review.getId())
                .moduleType(review.getModuleType())
                .parentType(review.getParentType())
                .parentId(review.getParentId())
                .wrongCount(review.getWrongCount())
                .reviewAttempts(review.getReviewAttempts())
                .status(review.getStatus())
                .firstWrongAt(review.getFirstWrongAt())
                .lastReviewedAt(review.getLastReviewedAt())
                .question(questionDto)
                .lessonTitle(lessonTitle)
                .lessonContent(lessonContent)
                .audioUrl(audioUrl)
                .timeLimit(timeLimit)
                .masteryLevel(review.getMasteryLevel() == null ? 0 : review.getMasteryLevel())
                .consecutiveCorrectCount(
                        review.getConsecutiveCorrectCount() == null ? 0 : review.getConsecutiveCorrectCount())
                .build();
    }

    private Map<String, Long> buildPendingCounts(Long userId) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ModuleType moduleType : ModuleType.values()) {
            counts.put(moduleType.name(), 0L);
        }

        for (Object[] row : reviewRepository.countPendingByModule(userId, WrongAnswerReviewStatus.PENDING)) {
            ModuleType moduleType = (ModuleType) row[0];
            Long count = ((Number) row[1]).longValue();
            counts.put(moduleType.name(), count);
        }

        return counts;
    }

    private String extractUserAnswer(SubmitAnswerRequest answer) {
        if (answer.getTextAnswer() != null && !answer.getTextAnswer().isBlank()) {
            return answer.getTextAnswer();
        }
        if (answer.getSelectedOptions() != null && !answer.getSelectedOptions().isEmpty()) {
            return answer.getSelectedOptions().toString();
        }
        return null;
    }

    @Transactional(readOnly = true)
    public WrongAnswerHubDto getHubOverview(Long userId) {
        boolean isPremium = premiumCheckService.isPremium(userId);
        List<WrongAnswerSessionSummaryDto> sessions = getSessionSummaries(userId);

        Integer remaining = null;
        Integer limit = null;

        if (!isPremium) {
            limit = Math.max(freeReviewDailyLimit, 1);
            UserActivity activity = userService.getUserActivity(userId);
            LocalDate today = LocalDate.now();

            int usedToday = 0;
            if (activity.getWrongAnswerReviewLastDate() != null
                    && today.equals(activity.getWrongAnswerReviewLastDate())) {
                usedToday = activity.getWrongAnswerReviewCountToday() == null ? 0
                        : activity.getWrongAnswerReviewCountToday();
            }
            remaining = Math.max(0, limit - usedToday);
        }

        return WrongAnswerHubDto.builder()
                .sessions(sessions)
                .remainingDailyAttempts(remaining)
                .dailyLimit(limit)
                .isPremium(isPremium)
                .build();
    }

    @Transactional(readOnly = true)
    public List<WrongAnswerSessionSummaryDto> getSessionSummaries(Long userId) {
        Map<String, Long> pendingCounts = buildPendingCounts(userId);
        return java.util.Arrays.asList(ModuleType.values()).stream()
                .filter(moduleType -> moduleType == ModuleType.GRAMMAR || moduleType == ModuleType.LISTENING || moduleType == ModuleType.READING)
                .map(moduleType -> {
                    long totalPending = pendingCounts.getOrDefault(moduleType.name(), 0L);
                    long totalResolved = getResolvedCountByModule(userId, moduleType);
                    return WrongAnswerSessionSummaryDto.builder()
                            .moduleType(moduleType)
                            .totalPending(totalPending)
                            .totalResolved(totalResolved)
                            .moduleDisplayName(moduleType.getDescription())
                            .description(getModuleDescription(moduleType))
                            .build();
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public WrongAnswerSessionDetailDto getSessionDetail(Long userId, ModuleType moduleType, int page, int size) {
        boolean premiumUser = premiumCheckService.isPremium(userId);
        if (page == 0) {
            checkDailyLimit(userId, premiumUser);
        }

        size = Math.min(size, 30);
        long totalPending = reviewRepository.countByUser_IdAndStatusAndModuleType(userId,
                WrongAnswerReviewStatus.PENDING, moduleType);
        long totalPages = (long) Math.ceil((double) totalPending / size);
        long currentPage = Math.min(page, totalPages > 0 ? totalPages - 1 : 0);

        List<UserQuestionReview> items = reviewRepository.findPendingByModulePaginated(
                userId,
                WrongAnswerReviewStatus.PENDING,
                moduleType,
                PageRequest.of((int) currentPage, size));

        return WrongAnswerSessionDetailDto.builder()
                .moduleType(moduleType)
                .moduleDisplayName(moduleType.getDescription())
                .totalPending(totalPending)
                .currentPage(currentPage + 1)
                .totalPages(totalPages)
                .itemsOnThisPage(items.size())
                .questions(items.stream().map(this::toQuestionSummary).toList())
                .build();
    }

    private WrongAnswerQuestionSummaryDto toQuestionSummary(UserQuestionReview review) {
        Question q = review.getQuestion();
        QuestionData normalizedData = q.getData();

        try {
            var learningDto = questionService.convertToDTOsForLearning(List.of(q)).stream().findFirst();
            if (learningDto.isPresent() && learningDto.get().getData() != null) {
                normalizedData = learningDto.get().getData();
            }
        } catch (Exception ignored) {
            // Fallback to raw data when normalization fails
        }

        String lessonTitle = null;
        String lessonContent = null;
        String audioUrl = null;
        Integer timeLimit = null;

        if (review.getParentType() == ParentType.READING || review.getParentType() == ParentType.LISTENING) {
            if (review.getParentType() == ParentType.READING) {
                var lessonOpt = readingLessonRepository.findById(review.getParentId());
                if (lessonOpt.isPresent()) {
                    var lesson = lessonOpt.get();
                    lessonTitle = lesson.getTitle();
                    lessonContent = lesson.getContent();
                    timeLimit = lesson.getTimeLimitSeconds();
                }
            } else if (review.getParentType() == ParentType.LISTENING) {
                var lessonOpt = listeningLessonRepository.findById(review.getParentId());
                if (lessonOpt.isPresent()) {
                    var lesson = lessonOpt.get();
                    lessonTitle = lesson.getTitle();
                    lessonContent = lesson.getTranscript();
                    audioUrl = lesson.getAudioUrl();
                    timeLimit = lesson.getTimeLimitSeconds();
                }
            }
        }

        String taskGroupName = null;
        String taskInstruction = null;
        if (q.getTaskGroup() != null) {
            taskGroupName = q.getTaskGroup().getTaskName();
            taskInstruction = q.getTaskGroup().getInstruction();
        }

        return WrongAnswerQuestionSummaryDto.builder()
                .reviewId(review.getId())
                .questionId(q.getId())
                .questionType(q.getQuestionType())
                .parentType(review.getParentType())
                .parentId(review.getParentId())
                .questionText(q.getQuestionText())
                .wrongCount(review.getWrongCount())
                .reviewAttempts(review.getReviewAttempts())
                .lastWrongAt(review.getLastWrongAt())
                .lessonTitle(lessonTitle)
                .lessonContent(lessonContent)
                .audioUrl(audioUrl)
                .timeLimit(timeLimit)
                .taskGroupName(taskGroupName)
                .taskInstruction(taskInstruction)
                .data(normalizedData)
                .masteryLevel(review.getMasteryLevel() == null ? 0 : review.getMasteryLevel())
                .consecutiveCorrectCount(
                        review.getConsecutiveCorrectCount() == null ? 0 : review.getConsecutiveCorrectCount())
                .build();
    }

    private String truncateQuestionText(String text) {
        if (text == null)
            return "";
        if (text.length() <= 200)
            return text;
        return text.substring(0, 200) + "...";
    }

    private long getResolvedCountByModule(Long userId, ModuleType moduleType) {
        List<Object[]> rows = reviewRepository.countByModuleAndStatus(userId, moduleType);
        return rows.stream()
                .filter(row -> WrongAnswerReviewStatus.RESOLVED.equals(row[1]))
                .mapToLong(row -> ((Number) row[2]).longValue())
                .findFirst()
                .orElse(0L);
    }

    private String getModuleDescription(ModuleType moduleType) {
        return switch (moduleType) {
            case GRAMMAR -> "Ngữ pháp tiếng Anh";
            case READING -> "Kỹ năng đọc hiểu";
            case LISTENING -> "Kỹ năng nghe hiểu";
        };
    }
}
