package com.manhhiepxyz.englishlearning.service.flashcard;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manhhiepxyz.englishlearning.dto.flashcard.request.GenerateFlashcardsWithAiRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardAiGenerationResponseDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardReviewItemDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.response.FlashcardTopicDto;
import com.manhhiepxyz.englishlearning.entity.flashcard.FlashcardTopic;
import com.manhhiepxyz.englishlearning.entity.flashcard.VocabularyNotebookItem;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.flashcard.VocabularyNotebookItemRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import com.manhhiepxyz.englishlearning.service.ai.provider.AIServiceRouter;
import com.manhhiepxyz.englishlearning.service.user.PremiumCheckService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlashcardAiGenerationService {

    private final FlashcardTopicService flashcardTopicService;
    private final VocabularyNotebookItemRepository notebookItemRepository;
    private final UserRepository userRepository;
    private final AIServiceRouter aiServiceRouter;
    private final PremiumCheckService premiumCheckService;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    /**
     * Gọi AI bên ngoài transaction — tránh TransactionTimedOutException
     * (mặc định spring.transaction.default-timeout=30s).
     */
    public FlashcardAiGenerationResponseDto generateFlashcards(Long userId, GenerateFlashcardsWithAiRequest request)
            throws Exception {
        premiumCheckService.requirePremium(userId);

        FlashcardTopic topic = flashcardTopicService.getOwnedTopic(userId, request.getTopicId());
        int requestedCount = request.getWordCount() == null ? 10 : request.getWordCount();
        EnglishLevel targetLevel = resolveTargetLevel(request.getLevel(), topic);

        String aiResponse = aiServiceRouter.generateForAnalysis(
                buildPrompt(topic, request.getInstruction(), requestedCount, targetLevel));
        AiWordBatch batch = objectMapper.readValue(extractJson(aiResponse), AiWordBatch.class);

        if (batch == null || batch.getItems() == null || batch.getItems().isEmpty()) {
            throw new IllegalStateException("AI không tạo được danh sách từ vựng hợp lệ");
        }

        return transactionTemplate.execute(
                status -> persistGeneratedFlashcards(userId, topic, batch, requestedCount));
    }

    private FlashcardAiGenerationResponseDto persistGeneratedFlashcards(
            Long userId,
            FlashcardTopic topic,
            AiWordBatch batch,
            int requestedCount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Set<String> seenWords = new HashSet<>();
        Set<String> existingWords = notebookItemRepository
                .findActiveEnglishWordsByUserIdAndTopicId(userId, topic.getId())
                .stream()
                .map(this::normalizeEnglishWord)
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.toSet());
        List<FlashcardReviewItemDto> savedItems = new ArrayList<>();
        int skippedCount = 0;
        LocalDateTime now = LocalDateTime.now();

        for (AiWordItem aiItem : batch.getItems()) {
            String englishWord = safeTrim(aiItem.getEnglishWord());
            String vietnameseMeaning = safeTrim(aiItem.getVietnameseMeaning());
            if (englishWord == null || vietnameseMeaning == null) {
                skippedCount += 1;
                continue;
            }

            String dedupeKey = normalizeEnglishWord(englishWord);
            if (dedupeKey == null || dedupeKey.isBlank()
                    || !seenWords.add(dedupeKey)
                    || existingWords.contains(dedupeKey)
                    || notebookItemRepository.existsByUserIdAndTopicIdAndEnglishWordIgnoreCaseAndIsActiveTrue(
                    userId,
                    topic.getId(),
                    englishWord)) {
                skippedCount += 1;
                continue;
            }

            VocabularyNotebookItem saved = notebookItemRepository.save(VocabularyNotebookItem.builder()
                    .user(user)
                    .topic(topic)
                    .englishWord(englishWord)
                    .vietnameseMeaning(vietnameseMeaning)
                    .pronunciation(safeTrim(aiItem.getPronunciation()))
                    .exampleSentence(safeTrim(aiItem.getExampleSentence()))
                    .build());

            savedItems.add(FlashcardReviewItemDto.builder()
                    .notebookItemId(saved.getId())
                    .topicId(topic.getId())
                    .topicName(topic.getName())
                    .englishWord(saved.getEnglishWord())
                    .vietnameseMeaning(saved.getVietnameseMeaning())
                    .pronunciation(saved.getPronunciation())
                    .exampleSentence(saved.getExampleSentence())
                    .isStarred(false)
                    .memoryLevel(0)
                    .nextReviewDate(now)
                    .build());

            existingWords.add(dedupeKey);
        }

        return FlashcardAiGenerationResponseDto.builder()
                .topic(FlashcardTopicDto.builder()
                        .id(topic.getId())
                        .name(topic.getName())
                        .description(topic.getDescription())
                        .level(topic.getLevel())
                        .totalCards(savedItems.size())
                        .dueCards(savedItems.size())
                        .createdAt(topic.getCreatedAt())
                        .build())
                .requestedCount(requestedCount)
                .generatedCount(savedItems.size())
                .skippedCount(skippedCount)
                .items(savedItems)
                .build();
    }

    private EnglishLevel resolveTargetLevel(EnglishLevel requestedLevel, FlashcardTopic topic) {
        if (requestedLevel != null) {
            return requestedLevel;
        }
        if (topic.getLevel() != null) {
            return topic.getLevel();
        }
        return EnglishLevel.A1;
    }

    private String buildPrompt(
            FlashcardTopic topic,
            String instruction,
            int requestedCount,
            EnglishLevel targetLevel) {
        return String.format("""
                You are an English vocabulary coach for a flashcard SRS app.

                TASK:
                Create EXACTLY %d useful vocabulary flashcards for the topic \"%s\".

                TARGET CEFR LEVEL: %s

                USER INSTRUCTION:
                \"%s\"

                RETURN ONLY VALID JSON with this exact shape:
                {
                  \"items\": [
                    {
                      \"englishWord\": \"environment\",
                      \"vietnameseMeaning\": \"moi truong\",
                      \"pronunciation\": \"/ɪnˈvaɪrənmənt/\",
                      \"exampleSentence\": \"We should protect the environment.\"
                    }
                  ]
                }

                RULES:
                1. Return exactly %d items unless the topic is impossible.
                2. Vocabulary difficulty and example sentences must match CEFR level %s.
                3. Each englishWord must be unique.
                4. vietnameseMeaning must be concise and natural Vietnamese.
                5. exampleSentence must be short, clear, and suitable for learners.
                6. pronunciation should be IPA when possible.
                7. No markdown, no explanation, no extra fields.
                """,
                requestedCount,
                topic.getName(),
                targetLevel.name(),
                instruction,
                requestedCount,
                targetLevel.name());
    }

    private String extractJson(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            throw new IllegalStateException("AI trả về nội dung rỗng");
        }

        String cleaned = rawResponse.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```json", "");
            cleaned = cleaned.replaceFirst("^```", "");
            cleaned = cleaned.replaceFirst("```$", "");
            cleaned = cleaned.trim();
        }

        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start >= 0 && end >= start) {
            return cleaned.substring(start, end + 1);
        }
        return cleaned;
    }

    private String safeTrim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim().replaceAll("\\s+", " ");
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeEnglishWord(String value) {
        String trimmed = safeTrim(value);
        if (trimmed == null) {
            return null;
        }
        return trimmed
                .toLowerCase(Locale.ROOT)
                .replaceAll("[\\p{Punct}]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class AiWordBatch {
        private List<AiWordItem> items;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class AiWordItem {
        private String englishWord;
        private String vietnameseMeaning;
        private String pronunciation;
        private String exampleSentence;
    }
}
