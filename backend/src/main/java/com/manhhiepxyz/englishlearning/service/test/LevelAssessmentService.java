package com.manhhiepxyz.englishlearning.service.test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manhhiepxyz.englishlearning.dto.question.response.QuestionResponseDTO;
import com.manhhiepxyz.englishlearning.entity.grammar.GrammarLesson;
import com.manhhiepxyz.englishlearning.entity.listening.ListeningLesson;
import com.manhhiepxyz.englishlearning.entity.question.Question;
import com.manhhiepxyz.englishlearning.entity.reading.ReadingLesson;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.grammar.GrammarLessonRepository;
import com.manhhiepxyz.englishlearning.repository.listening.ListeningLessonRepository;
import com.manhhiepxyz.englishlearning.repository.question.QuestionRepository;
import com.manhhiepxyz.englishlearning.repository.reading.ReadingLessonRepository;
import com.manhhiepxyz.englishlearning.repository.topic.TopicRepository;
import com.manhhiepxyz.englishlearning.service.question.AnswerValidationService;
import com.manhhiepxyz.englishlearning.service.question.QuestionService;
import com.manhhiepxyz.englishlearning.service.user.UserService;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class LevelAssessmentService {

    public static final String LEVEL_ASSESSMENT_MARKER = "LEVEL_ASSESSMENT";

    private static final int GRAMMAR_LIMIT = 10;
    private static final int READING_LIMIT = 7;
    private static final int LISTENING_LIMIT = 7;
    private static final int TIME_LIMIT_SECONDS = 20 * 60;

    private final GrammarLessonRepository grammarLessonRepository;
    private final ReadingLessonRepository readingLessonRepository;
    private final ListeningLessonRepository listeningLessonRepository;
    private final QuestionRepository questionRepository;
    private final TopicRepository topicRepository;
    private final UserService userService;
    private final AnswerValidationService answerValidationService;
    private final QuestionService questionService;

    @Transactional(readOnly = true)
    public LevelAssessmentTestResponse getLevelAssessment(EnglishLevel targetLevel) {
        if (targetLevel == null) {
            throw new IllegalArgumentException("Thiếu targetLevel để lấy đề tự đánh giá");
        }

        Long userId = userService.getCurrentUser().getId();
        List<LevelAssessmentSection> sections = List.of(
                buildGrammarSection(targetLevel),
                buildReadingSection(targetLevel),
                buildListeningSection(targetLevel));

        int totalQuestions = calculateTotalQuestions(sections);

        log.info("Generated level assessment for user {} and level {} with {} questions",
                userId, targetLevel, totalQuestions);

        return LevelAssessmentTestResponse.builder()
                .targetLevel(targetLevel)
                .sections(sections)
                .totalQuestions(totalQuestions)
                .timeLimitSeconds(TIME_LIMIT_SECONDS)
                .build();
    }

    @Transactional(readOnly = true)
    public LevelAssessmentResultResponse submitAssessment(LevelAssessmentSubmitRequest submitRequest) {
        validateSubmission(submitRequest);

        int correctAnswers = 0;
        int totalQuestions = submitRequest.getAnswers().size();

        for (AnswerSubmission answer : submitRequest.getAnswers()) {
            Question question = questionRepository.findById(answer.getQuestionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + answer.getQuestionId()));

            var result = answerValidationService.validateAnswer(
                    question,
                    answer.getSelectedOptions(),
                    answer.getTextAnswer());

            if (Boolean.TRUE.equals(result.getIsCorrect())) {
                correctAnswers++;
            }
        }

        double score = Math.round((correctAnswers * 100.0) / totalQuestions);
        int passThreshold = getPassThreshold(submitRequest.getTargetLevel());
        boolean passed = score >= passThreshold;

        return LevelAssessmentResultResponse.builder()
                .targetLevel(submitRequest.getTargetLevel())
                .passed(passed)
                .score(score)
                .correctAnswers(correctAnswers)
                .totalQuestions(totalQuestions)
                .passThreshold(passThreshold)
                .resultMessage(buildResultMessage(submitRequest.getTargetLevel(), passed, score, passThreshold))
                .assessmentSummary(buildAssessmentSummary(submitRequest.getTargetLevel(), passed))
                .build();
    }

    private LevelAssessmentSection buildGrammarSection(EnglishLevel targetLevel) {
        Long topicId = getAssessmentTopicId(ModuleType.GRAMMAR, targetLevel);
        List<GrammarLesson> lessons = grammarLessonRepository.findAllByTopicIdOrderByOrderIndexAsc(topicId);

        if (lessons.isEmpty()) {
            throw new IllegalStateException("Không tìm thấy đề Grammar cho level " + targetLevel);
        }

        List<QuestionResponseDTO> questions = new ArrayList<>();
        for (GrammarLesson lesson : lessons) {
            questions.addAll(questionService.convertToDTOsForLearning(
                    questionService.loadQuestionsByParent(ParentType.GRAMMAR, lesson.getId())));
        }

        Collections.shuffle(questions);

        return LevelAssessmentSection.builder()
                .sectionType("GRAMMAR")
                .title("Grammar")
                .questions(questions.stream().limit(GRAMMAR_LIMIT).toList())
                .build();
    }

    private LevelAssessmentSection buildReadingSection(EnglishLevel targetLevel) {
        Long topicId = getAssessmentTopicId(ModuleType.READING, targetLevel);
        List<ReadingLesson> lessons = readingLessonRepository.findAllByTopicIdOrderByOrderIndexAsc(topicId);

        if (lessons.isEmpty()) {
            throw new IllegalStateException("Không tìm thấy đề Reading cho level " + targetLevel);
        }

        ReadingLesson lesson = lessons.get(0);
        List<QuestionResponseDTO> questions = questionService.convertToDTOsForLearning(
                questionService.loadQuestionsByParent(ParentType.READING, lesson.getId()));
        Collections.shuffle(questions);

        return LevelAssessmentSection.builder()
                .sectionType("READING")
                .title(lesson.getTitle())
                .content(lesson.getContent())
                .contentTranslation(lesson.getContentTranslation())
                .questions(questions.stream().limit(READING_LIMIT).toList())
                .build();
    }

    private LevelAssessmentSection buildListeningSection(EnglishLevel targetLevel) {
        Long topicId = getAssessmentTopicId(ModuleType.LISTENING, targetLevel);
        List<ListeningLesson> lessons = listeningLessonRepository.findAllByTopicIdOrderByOrderIndexAsc(topicId);

        if (lessons.isEmpty()) {
            throw new IllegalStateException("Không tìm thấy đề Listening cho level " + targetLevel);
        }

        ListeningLesson lesson = lessons.get(0);
        List<QuestionResponseDTO> questions = questionService.convertToDTOsForLearning(
                questionService.loadQuestionsByParent(ParentType.LISTENING, lesson.getId()));
        Collections.shuffle(questions);

        return LevelAssessmentSection.builder()
                .sectionType("LISTENING")
                .title(lesson.getTitle())
                .audioUrl(lesson.getAudioUrl())
                .transcript(lesson.getTranscript())
                .transcriptTranslation(lesson.getTranscriptTranslation())
                .questions(questions.stream().limit(LISTENING_LIMIT).toList())
                .build();
    }

    private void validateSubmission(LevelAssessmentSubmitRequest request) {
        if (request == null || request.getTargetLevel() == null) {
            throw new IllegalArgumentException("Thiếu targetLevel khi nộp bài tự đánh giá");
        }
        if (request.getAnswers() == null || request.getAnswers().isEmpty()) {
            throw new IllegalArgumentException("Không có câu trả lời nào được submit");
        }

        Set<Long> questionIds = new HashSet<>();
        for (AnswerSubmission answer : request.getAnswers()) {
            if (answer.getQuestionId() == null) {
                throw new IllegalArgumentException("Có câu trả lời bị thiếu questionId");
            }
            if (!questionIds.add(answer.getQuestionId())) {
                throw new IllegalArgumentException("Trùng lặp câu trả lời cho question ID: " + answer.getQuestionId());
            }
        }
    }

    private Long getAssessmentTopicId(ModuleType moduleType, EnglishLevel targetLevel) {
        List<Long> ids = topicRepository.findAssessmentTopicIdsByModuleTypeAndLevelRequired(moduleType, targetLevel);
        if (ids == null || ids.isEmpty()) {
            throw new IllegalStateException(
                    String.format("Không tìm thấy đề tự đánh giá cho module %s và level %s", moduleType, targetLevel));
        }
        return ids.get(0); // Lấy topic đầu tiên (orderIndex nhỏ nhất)
    }

    private int calculateTotalQuestions(List<LevelAssessmentSection> sections) {
        return sections.stream().mapToInt(section -> section.getQuestions().size()).sum();
    }

    private int getPassThreshold(EnglishLevel targetLevel) {
        return switch (targetLevel) {
            case A1 -> 60;
            case A2 -> 65;
            case B1 -> 70;
            case B2 -> 75;
            case C1 -> 80;
            case C2 -> 85;
        };
    }

    private String buildResultMessage(EnglishLevel targetLevel, boolean passed, double score, int passThreshold) {
        if (passed) {
            return String.format("Bạn đã đạt %s với %.0f%%, vượt ngưỡng yêu cầu %d%%.",
                    targetLevel, score, passThreshold);
        }
        return String.format("Bạn chưa đạt %s. Kết quả hiện tại là %.0f%%, trong khi ngưỡng yêu cầu là %d%%.",
                targetLevel, score, passThreshold);
    }

    private String buildAssessmentSummary(EnglishLevel targetLevel, boolean passed) {
        if (passed) {
            return String.format("Kết quả này cho thấy bạn đang xử lý ổn bộ câu hỏi ở mức %s.", targetLevel);
        }
        return String.format("Bạn nên luyện thêm trước khi tự đánh giá lại ở mức %s.", targetLevel);
    }

    @Data
    @Builder
    public static class LevelAssessmentTestResponse {
        private EnglishLevel targetLevel;
        private List<LevelAssessmentSection> sections;
        private Integer totalQuestions;
        private Integer timeLimitSeconds;
    }

    @Data
    @Builder
    public static class LevelAssessmentSection {
        private String sectionType;
        private String title;
        private String content;
        private String contentTranslation;
        private String audioUrl;
        private String transcript;
        private String transcriptTranslation;
        private List<QuestionResponseDTO> questions;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LevelAssessmentSubmitRequest {
        private EnglishLevel targetLevel;
        private List<AnswerSubmission> answers;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerSubmission {
        private Long questionId;
        private List<Long> selectedOptions;
        private String textAnswer;
    }

    @Data
    @Builder
    public static class LevelAssessmentResultResponse {
        private EnglishLevel targetLevel;
        private Boolean passed;
        private Double score;
        private Integer correctAnswers;
        private Integer totalQuestions;
        private Integer passThreshold;
        private String resultMessage;
        private String assessmentSummary;
    }
}
