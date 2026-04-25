package com.manhhiepxyz.englishlearning.service.topic;

import com.manhhiepxyz.englishlearning.dto.topic.TopicUserDto;
import com.manhhiepxyz.englishlearning.dto.grammar.GrammarLessonDTO;
import com.manhhiepxyz.englishlearning.dto.listening.ListeningLessonDTO;
import com.manhhiepxyz.englishlearning.dto.reading.ReadingLessonDTO;
import com.manhhiepxyz.englishlearning.entity.topic.Topic;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.topic.TopicRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import com.manhhiepxyz.englishlearning.service.grammar.GrammarLearningService;
import com.manhhiepxyz.englishlearning.service.listening.ListeningLearningService;
import com.manhhiepxyz.englishlearning.service.reading.ReadingLearningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserTopicService {

    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    
    // Inject các Service học tập
    private final ListeningLearningService listeningService;
    private final ReadingLearningService readingService;
    private final GrammarLearningService grammarService;

    /**
     * Lấy danh sách Topic theo Module dành cho User (Kèm bài học & tiến độ).
     * CHỈ lấy learning topics (isAssessment = false).
     */
    @Transactional(readOnly = true)
    public List<TopicUserDto> getTopicsForUser(ModuleType moduleType, Long userId, String levelFilter) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // ✅ Chỉnh sửa: Sử dụng phương thức đã lọc isAssessment = false
        List<Topic> topics = topicRepository
            .findByModuleTypeAndIsActiveAndIsAssessmentFalseOrderByOrderIndexAsc(moduleType, true);

        if (topics.isEmpty()) {
            return Collections.emptyList();
        }

        // Lọc theo level nếu được cung cấp
        if (levelFilter != null && !levelFilter.isEmpty()) {
            try {
                EnglishLevel level = EnglishLevel.valueOf(levelFilter.toUpperCase());
                topics = topics.stream()
                    .filter(t -> t.getLevelRequired() == level)
                    .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid level filter: {}", levelFilter);
            }
        }

        return topics.stream().map(topic -> {
            TopicUserDto dto = mapToDto(topic);

            List<?> lessons = switch (moduleType) {
                case LISTENING -> listeningService.getAllLessonsForUser(userId, topic.getId());
                case READING -> readingService.getAllLessonsForUser(userId, topic.getId());
                case GRAMMAR -> grammarService.getAllLessonsForUser(userId, topic.getId());
                default -> Collections.emptyList();
            };

            dto.setLessons(lessons);
            dto.setTotalLessons(lessons.size());

            int completedCount = (int) countCompleted(lessons);
            dto.setCompletedLessons(completedCount);
            dto.setCompletionPercentage(calculateCompletionPercentage(completedCount, lessons.size()));
            dto.setStatus(resolveTopicStatus(completedCount, lessons.size()));
            dto.setEstimatedMinutes(calculateEstimatedMinutes(lessons));
            populateNextLesson(dto, lessons);

            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Lấy danh sách Topics với Sequential Locking.
     * CHỈ lấy learning topics (isAssessment = false).
     */
    @Transactional(readOnly = true)
    public List<TopicUserDto> getTopicsForUserWithSequentialLock(ModuleType moduleType, Long userId, String levelFilter) {
        // ✅ Chỉnh sửa: Sử dụng phương thức đã lọc isAssessment = false
        List<Topic> topics = topicRepository
            .findByModuleTypeAndIsActiveAndIsAssessmentFalseOrderByOrderIndexAsc(moduleType, true);

        if (topics.isEmpty()) {
            return Collections.emptyList();
        }

        // Lọc theo level nếu được cung cấp
        if (levelFilter != null && !levelFilter.isEmpty()) {
            try {
                EnglishLevel level = EnglishLevel.valueOf(levelFilter.toUpperCase());
                topics = topics.stream()
                    .filter(t -> t.getLevelRequired() == level)
                    .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid level filter: {}", levelFilter);
            }
        }

        // Xử lý sequential locking
        AtomicBoolean previousTopicCompleted = new AtomicBoolean(true);
        
        return topics.stream().map(topic -> {
            TopicUserDto dto = mapToDto(topic);

            List<?> lessons = switch (moduleType) {
                case LISTENING -> listeningService.getAllLessonsForUser(userId, topic.getId());
                case READING -> readingService.getAllLessonsForUser(userId, topic.getId());
                case GRAMMAR -> grammarService.getAllLessonsForUser(userId, topic.getId());
                default -> Collections.emptyList();
            };

            dto.setLessons(lessons);
            dto.setTotalLessons(lessons.size());

            int completedCount = (int) countCompleted(lessons);
            dto.setCompletedLessons(completedCount);
            dto.setCompletionPercentage(calculateCompletionPercentage(completedCount, lessons.size()));
            dto.setStatus(resolveTopicStatus(completedCount, lessons.size()));
            dto.setEstimatedMinutes(calculateEstimatedMinutes(lessons));
            populateNextLesson(dto, lessons);

            // Sequential locking: topic N bị khóa nếu topic N-1 chưa hoàn thành
            if (!previousTopicCompleted.get() && completedCount == 0) {
                dto.setIsLocked(true);
                dto.setLockMessage("Hoàn thành topic trước để mở khóa");
            } else {
                dto.setIsLocked(false);
                dto.setLockMessage(null);
            }

            // Cập nhật trạng thái cho topic tiếp theo
            previousTopicCompleted.set(completedCount >= lessons.size() && !lessons.isEmpty());

            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Lấy chi tiết một Topic theo ID.
     */
    @Transactional(readOnly = true)
    public TopicUserDto getTopicDetail(ModuleType moduleType, Long topicId, Long userId) {
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Topic topic = topicRepository.findById(topicId)
            .orElseThrow(() -> new ResourceNotFoundException("Topic not found with id: " + topicId));

        // Validate module type
        if (topic.getModuleType() != moduleType) {
            throw new ResourceNotFoundException("Topic not found for module: " + moduleType);
        }

        TopicUserDto dto = mapToDto(topic);

        List<?> lessons = switch (moduleType) {
            case LISTENING -> listeningService.getAllLessonsForUser(userId, topic.getId());
            case READING -> readingService.getAllLessonsForUser(userId, topic.getId());
            case GRAMMAR -> grammarService.getAllLessonsForUser(userId, topic.getId());
            default -> Collections.emptyList();
        };

        dto.setIsLocked(false);
        dto.setLockMessage(null);
        dto.setLessons(lessons);
        dto.setTotalLessons(lessons.size());

        int completedCount = (int) countCompleted(lessons);
        dto.setCompletedLessons(completedCount);
        dto.setCompletionPercentage(calculateCompletionPercentage(completedCount, lessons.size()));
        dto.setStatus(resolveTopicStatus(completedCount, lessons.size()));
        dto.setEstimatedMinutes(calculateEstimatedMinutes(lessons));
        populateNextLesson(dto, lessons);

        return dto;
    }

    private TopicUserDto mapToDto(Topic topic) {
        return TopicUserDto.builder()
                .id(topic.getId())
                .name(topic.getName())
                .description(topic.getDescription())
                .moduleType(topic.getModuleType())
                .orderIndex(topic.getOrderIndex())
                .levelRequired(topic.getLevelRequired())
                .levelLabel(getLevelLabel(topic.getLevelRequired()))
                .imageUrl(getTopicImage(topic.getModuleType(), topic.getOrderIndex()))
                .isAssessment(topic.getIsAssessment())
                .build();
    }

    private String getLevelLabel(EnglishLevel level) {
        if (level == null) return null;
        return switch (level) {
            case A1 -> "A1 - Beginner";
            case A2 -> "A2 - Elementary";
            case B1 -> "B1 - Intermediate";
            case B2 -> "B2 - Upper Intermediate";
            case C1 -> "C1 - Advanced";
            case C2 -> "C2 - Proficiency";
        };
    }

    private String getTopicImage(ModuleType moduleType, Integer orderIndex) {
        return switch (moduleType) {
            case GRAMMAR -> "✏️";
            case READING -> "📖";
            case LISTENING -> "🎧";
            default -> "📚";
        };
    }

    private long countCompleted(List<?> lessons) {
        if (lessons == null || lessons.isEmpty()) return 0;
        
        return lessons.stream().filter(lesson -> {
            try {
                var method = lesson.getClass().getMethod("getIsCompleted");
                Object result = method.invoke(lesson);
                return Boolean.TRUE.equals(result);
            } catch (Exception e) {
                return false;
            }
        }).count();
    }

    private int calculateCompletionPercentage(int completedLessons, int totalLessons) {
        if (totalLessons <= 0) {
            return 0;
        }
        return (int) Math.round(((double) completedLessons / totalLessons) * 100.0);
    }

    private int calculateEstimatedMinutes(List<?> lessons) {
        if (lessons == null || lessons.isEmpty()) return 0;
        int totalSeconds = 0;
        for (Object lesson : lessons) {
            try {
                var method = lesson.getClass().getMethod("getTimeLimitSeconds");
                Object result = method.invoke(lesson);
                if (result != null) {
                    totalSeconds += (Integer) result;
                }
            } catch (Exception e) {
                // ignore
            }
        }
        return Math.max(1, totalSeconds / 60);
    }

    private String resolveTopicStatus(int completedLessons, int totalLessons) {
        if (totalLessons <= 0 || completedLessons <= 0) {
            return "NOT_STARTED";
        }
        if (completedLessons >= totalLessons) {
            return "COMPLETED";
        }
        return "IN_PROGRESS";
    }

    private void populateNextLesson(TopicUserDto dto, List<?> lessons) {
        if (lessons == null || lessons.isEmpty()) {
            return;
        }

        for (Object lesson : lessons) {
            if (isLessonAvailableButNotCompleted(lesson)) {
                dto.setNextLessonId(extractLessonId(lesson));
                dto.setNextLessonTitle(extractLessonTitle(lesson));
                return;
            }
        }
    }

    private boolean isLessonAvailableButNotCompleted(Object lesson) {
        if (lesson instanceof GrammarLessonDTO dto) {
            return Boolean.TRUE.equals(dto.getIsUnlocked()) && !Boolean.TRUE.equals(dto.getIsCompleted());
        }
        if (lesson instanceof ReadingLessonDTO dto) {
            return Boolean.TRUE.equals(dto.getIsUnlocked()) && !Boolean.TRUE.equals(dto.getIsCompleted());
        }
        if (lesson instanceof ListeningLessonDTO dto) {
            return Boolean.TRUE.equals(dto.getIsUnlocked()) && !Boolean.TRUE.equals(dto.getIsCompleted());
        }
        return false;
    }

    private Long extractLessonId(Object lesson) {
        if (lesson instanceof GrammarLessonDTO dto) {
            return dto.getId();
        }
        if (lesson instanceof ReadingLessonDTO dto) {
            return dto.getId();
        }
        if (lesson instanceof ListeningLessonDTO dto) {
            return dto.getId();
        }
        return null;
    }

    private String extractLessonTitle(Object lesson) {
        if (lesson instanceof GrammarLessonDTO dto) {
            return dto.getTitle();
        }
        if (lesson instanceof ReadingLessonDTO dto) {
            return dto.getTitle();
        }
        if (lesson instanceof ListeningLessonDTO dto) {
            return dto.getTitle();
        }
        return null;
    }
}
