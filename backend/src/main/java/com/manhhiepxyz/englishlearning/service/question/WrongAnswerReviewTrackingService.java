package com.manhhiepxyz.englishlearning.service.question;

import com.manhhiepxyz.englishlearning.dto.question.helper.QuestionResultDTO;
import com.manhhiepxyz.englishlearning.dto.question.request.SubmitAnswerRequest;
import com.manhhiepxyz.englishlearning.entity.question.Question;
import com.manhhiepxyz.englishlearning.entity.question.UserQuestionReview;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.enums.WrongAnswerReviewStatus;
import com.manhhiepxyz.englishlearning.repository.question.UserQuestionReviewRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WrongAnswerReviewTrackingService {

    private final UserQuestionReviewRepository reviewRepository;
    private final UserRepository userRepository;

    @Transactional
    public void trackLessonSubmission(Long userId,
            List<Question> questions,
            List<SubmitAnswerRequest> answers,
            List<QuestionResultDTO> results,
            ModuleType moduleType) {
        if (questions == null || questions.isEmpty() || results == null || results.isEmpty()) {
            return;
        }

        User user = userRepository.getReferenceById(userId);
        Map<Long, SubmitAnswerRequest> answerMap = answers == null ? Map.of()
                : answers.stream().filter(Objects::nonNull)
                        .collect(Collectors.toMap(SubmitAnswerRequest::getQuestionId, a -> a, (a, b) -> a));

        for (int i = 0; i < questions.size() && i < results.size(); i++) {
            Question question = questions.get(i);
            QuestionResultDTO result = results.get(i);
            SubmitAnswerRequest answer = answerMap.get(question.getId());

            UserQuestionReview review = reviewRepository.findByUser_IdAndQuestion_Id(userId, question.getId())
                    .orElse(null);
            boolean isCorrect = Boolean.TRUE.equals(result.getIsCorrect());

            if (isCorrect) {
                if (review != null && review.getStatus() == WrongAnswerReviewStatus.PENDING) {
                    resolveReview(review, answer);
                    reviewRepository.save(review);
                }
                continue;
            }

            if (review == null) {
                review = UserQuestionReview.builder()
                        .user(user)
                        .question(question)
                        .moduleType(moduleType)
                        .parentType(question.getParentType())
                        .parentId(question.getParentId())
                        .status(WrongAnswerReviewStatus.PENDING)
                        .wrongCount(0)
                        .reviewAttempts(0)
                        .build();
            }

            markPending(review, answer, moduleType);
            reviewRepository.save(review);
        }
    }

    private void resolveReview(UserQuestionReview review, SubmitAnswerRequest answer) {
        LocalDateTime now = LocalDateTime.now();
        review.setStatus(WrongAnswerReviewStatus.RESOLVED);
        review.setResolvedAt(now);
        review.setLastReviewedAt(now);
        review.setLastUserAnswer(extractUserAnswer(answer));
        review.setMasteryLevel(2);
        review.setConsecutiveCorrectCount(2);
    }

    private void markPending(UserQuestionReview review, SubmitAnswerRequest answer, ModuleType moduleType) {
        LocalDateTime now = LocalDateTime.now();
        review.setStatus(WrongAnswerReviewStatus.PENDING);
        review.setModuleType(moduleType);
        review.setResolvedAt(null);
        review.setLastReviewedAt(now);
        review.setLastWrongAt(now);
        review.setLastUserAnswer(extractUserAnswer(answer));
        review.setWrongCount((review.getWrongCount() == null ? 0 : review.getWrongCount()) + 1);
        review.setMasteryLevel(0);
        review.setConsecutiveCorrectCount(0);
        if (review.getFirstWrongAt() == null) {
            review.setFirstWrongAt(now);
        }
    }

    private String extractUserAnswer(SubmitAnswerRequest answer) {
        if (answer == null) {
            return null;
        }
        if (answer.getTextAnswer() != null && !answer.getTextAnswer().isBlank()) {
            return answer.getTextAnswer();
        }
        if (answer.getSelectedOptions() != null && !answer.getSelectedOptions().isEmpty()) {
            return answer.getSelectedOptions().toString();
        }
        return null;
    }
}
