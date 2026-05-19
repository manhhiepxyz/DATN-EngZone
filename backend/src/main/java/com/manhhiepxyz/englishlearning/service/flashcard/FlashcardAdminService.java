package com.manhhiepxyz.englishlearning.service.flashcard;

import com.manhhiepxyz.englishlearning.dto.PaginatedResponse;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.AdminFlashcardTopicDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.AdminVocabularyItemDto;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.CreateAdminVocabularyRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.CreateSystemFlashcardTopicRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.UpdateAdminVocabularyRequest;
import com.manhhiepxyz.englishlearning.dto.flashcard.admin.UpdateSystemFlashcardTopicRequest;
import com.manhhiepxyz.englishlearning.entity.flashcard.FlashcardTopic;
import com.manhhiepxyz.englishlearning.entity.flashcard.VocabularyNotebookItem;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.flashcard.FlashcardTopicRepository;
import com.manhhiepxyz.englishlearning.repository.flashcard.UserFlashcardTopicSubscriptionRepository;
import com.manhhiepxyz.englishlearning.repository.flashcard.VocabularyNotebookItemRepository;
import com.manhhiepxyz.englishlearning.util.PaginationHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FlashcardAdminService {

    private final FlashcardTopicRepository flashcardTopicRepository;
    private final VocabularyNotebookItemRepository notebookItemRepository;
    private final UserFlashcardTopicSubscriptionRepository subscriptionRepository;

    @Transactional(readOnly = true)
    public PaginatedResponse<AdminFlashcardTopicDto> getSystemTopics(
            EnglishLevel level, Boolean isActive, String search, int page, int size, String sort) {
        Pageable pageable = PaginationHelper.createPageable(page, size, sort != null ? sort : "createdAt:desc");
        String normalizedSearch = normalizeSearch(search);
        Page<FlashcardTopic> topicPage = flashcardTopicRepository.findSystemTopicsAdmin(
                level, isActive, normalizedSearch, pageable);
        return PaginationHelper.toPaginatedResponse(topicPage, this::mapTopicToDto);
    }

    @Transactional(readOnly = true)
    public AdminFlashcardTopicDto getSystemTopicById(Long id) {
        return mapTopicToDto(getSystemTopicEntity(id));
    }

    @Transactional
    public AdminFlashcardTopicDto createSystemTopic(CreateSystemFlashcardTopicRequest request) {
        String name = request.getName().trim();
        if (flashcardTopicRepository.existsByUserIsNullAndLevelAndNameIgnoreCaseAndIsActiveTrue(
                request.getLevel(), name)) {
            throw new IllegalArgumentException("Da ton tai chu de he thong cung ten o cap do nay");
        }

        FlashcardTopic topic = flashcardTopicRepository.save(FlashcardTopic.builder()
                .user(null)
                .level(request.getLevel())
                .name(name)
                .description(trimOrNull(request.getDescription()))
                .isActive(true)
                .build());

        return mapTopicToDto(topic);
    }

    @Transactional
    public AdminFlashcardTopicDto updateSystemTopic(Long id, UpdateSystemFlashcardTopicRequest request) {
        FlashcardTopic topic = getSystemTopicEntity(id);
        EnglishLevel level = request.getLevel() != null ? request.getLevel() : topic.getLevel();
        String name = request.getName().trim();

        if (flashcardTopicRepository.existsByUserIsNullAndLevelAndNameIgnoreCaseAndIsActiveTrueAndIdNot(
                level, name, id)) {
            throw new IllegalArgumentException("Da ton tai chu de he thong cung ten o cap do nay");
        }

        topic.setName(name);
        topic.setDescription(trimOrNull(request.getDescription()));
        topic.setLevel(level);
        return mapTopicToDto(flashcardTopicRepository.save(topic));
    }

    @Transactional
    public AdminFlashcardTopicDto toggleSystemTopic(Long id) {
        FlashcardTopic topic = getSystemTopicEntity(id);
        topic.setIsActive(!Boolean.TRUE.equals(topic.getIsActive()));
        return mapTopicToDto(flashcardTopicRepository.save(topic));
    }

    @Transactional
    public void deleteSystemTopic(Long id) {
        FlashcardTopic topic = getSystemTopicEntity(id);
        topic.setIsActive(false);
        flashcardTopicRepository.save(topic);

        List<VocabularyNotebookItem> items = notebookItemRepository.findByTopicIdAndUserIsNull(id);
        for (VocabularyNotebookItem item : items) {
            item.setIsActive(false);
        }
        notebookItemRepository.saveAll(items);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AdminVocabularyItemDto> getVocabularyItems(
            Long topicId, Boolean isActive, String search, int page, int size, String sort) {
        getSystemTopicEntity(topicId);
        Pageable pageable = PaginationHelper.createPageable(page, size, sort != null ? sort : "createdAt:asc");
        String normalizedSearch = normalizeSearch(search);
        Page<VocabularyNotebookItem> itemPage = notebookItemRepository.findSystemItemsByTopicAdmin(
                topicId, isActive, normalizedSearch, pageable);
        return PaginationHelper.toPaginatedResponse(itemPage, item -> mapItemToDto(item, topicId));
    }

    @Transactional
    public AdminVocabularyItemDto addVocabularyItem(Long topicId, CreateAdminVocabularyRequest request) {
        FlashcardTopic topic = getSystemTopicEntity(topicId);
        String englishWord = request.getEnglishWord().trim();

        if (notebookItemRepository.existsByTopicIdAndUserIsNullAndEnglishWordIgnoreCaseAndIsActiveTrue(
                topicId, englishWord)) {
            throw new IllegalArgumentException("Tu vung da ton tai trong chu de nay");
        }

        VocabularyNotebookItem item = notebookItemRepository.save(VocabularyNotebookItem.builder()
                .user(null)
                .topic(topic)
                .englishWord(englishWord)
                .vietnameseMeaning(request.getVietnameseMeaning().trim())
                .pronunciation(trimOrNull(request.getPronunciation()))
                .exampleSentence(trimOrNull(request.getExampleSentence()))
                .isActive(true)
                .build());

        return mapItemToDto(item, topicId);
    }

    @Transactional
    public AdminVocabularyItemDto updateVocabularyItem(Long itemId, UpdateAdminVocabularyRequest request) {
        VocabularyNotebookItem item = getSystemVocabularyEntity(itemId);
        Long topicId = item.getTopic().getId();
        String englishWord = request.getEnglishWord().trim();

        if (notebookItemRepository.existsByTopicIdAndUserIsNullAndEnglishWordIgnoreCaseAndIsActiveTrueAndIdNot(
                topicId, englishWord, itemId)) {
            throw new IllegalArgumentException("Tu vung da ton tai trong chu de nay");
        }

        item.setEnglishWord(englishWord);
        item.setVietnameseMeaning(request.getVietnameseMeaning().trim());
        item.setPronunciation(trimOrNull(request.getPronunciation()));
        item.setExampleSentence(trimOrNull(request.getExampleSentence()));
        return mapItemToDto(notebookItemRepository.save(item), topicId);
    }

    @Transactional
    public AdminVocabularyItemDto toggleVocabularyItem(Long itemId) {
        VocabularyNotebookItem item = getSystemVocabularyEntity(itemId);
        item.setIsActive(!Boolean.TRUE.equals(item.getIsActive()));
        return mapItemToDto(notebookItemRepository.save(item), item.getTopic().getId());
    }

    @Transactional
    public void deleteVocabularyItem(Long itemId) {
        VocabularyNotebookItem item = getSystemVocabularyEntity(itemId);
        item.setIsActive(false);
        notebookItemRepository.save(item);
    }

    FlashcardTopic getSystemTopicEntity(Long id) {
        return flashcardTopicRepository.findByIdAndUserIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("System flashcard topic not found"));
    }

    VocabularyNotebookItem getSystemVocabularyEntity(Long itemId) {
        return notebookItemRepository.findByIdAndUserIsNull(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("System vocabulary item not found"));
    }

    private AdminFlashcardTopicDto mapTopicToDto(FlashcardTopic topic) {
        long cardCount = notebookItemRepository.countByTopicIdAndUserIsNullAndIsActiveTrue(topic.getId());
        long subscriberCount = subscriptionRepository.countByTopicId(topic.getId());
        return AdminFlashcardTopicDto.builder()
                .id(topic.getId())
                .name(topic.getName())
                .description(topic.getDescription())
                .level(topic.getLevel())
                .isActive(topic.getIsActive())
                .cardCount(cardCount)
                .subscriberCount(subscriberCount)
                .createdAt(topic.getCreatedAt())
                .modifiedAt(topic.getModifiedAt())
                .build();
    }

    private AdminVocabularyItemDto mapItemToDto(VocabularyNotebookItem item, Long topicId) {
        String topicName = item.getTopic() != null ? item.getTopic().getName() : null;
        return AdminVocabularyItemDto.builder()
                .id(item.getId())
                .topicId(topicId)
                .topicName(topicName)
                .englishWord(item.getEnglishWord())
                .vietnameseMeaning(item.getVietnameseMeaning())
                .pronunciation(item.getPronunciation())
                .exampleSentence(item.getExampleSentence())
                .isActive(item.getIsActive())
                .createdAt(item.getCreatedAt())
                .modifiedAt(item.getModifiedAt())
                .build();
    }

    private String normalizeSearch(String search) {
        if (search == null) {
            return null;
        }
        String trimmed = search.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
