package com.manhhiepxyz.englishlearning.entity.question;

import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.enums.WrongAnswerReviewStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_question_reviews", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_question_review_user_question", columnNames = { "user_id", "question_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserQuestionReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Enumerated(EnumType.STRING)
    @Column(name = "module_type", nullable = false, length = 20)
    private ModuleType moduleType;

    @Enumerated(EnumType.STRING)
    @Column(name = "parent_type", nullable = false, length = 30)
    private ParentType parentType;

    @Column(name = "parent_id", nullable = false)
    private Long parentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private WrongAnswerReviewStatus status = WrongAnswerReviewStatus.PENDING;

    @Column(name = "wrong_count", nullable = false)
    @Builder.Default
    private Integer wrongCount = 0;

    @Column(name = "review_attempts", nullable = false)
    @Builder.Default
    private Integer reviewAttempts = 0;

    @Column(name = "last_user_answer", columnDefinition = "TEXT")
    private String lastUserAnswer;

    @Column(name = "mastery_level", nullable = false)
    @Builder.Default
    private Integer masteryLevel = 0; // 0: Weak, 1: Improving, 2: Mastered (Resolved)

    @Column(name = "consecutive_correct_count", nullable = false)
    @Builder.Default
    private Integer consecutiveCorrectCount = 0;

    @Column(name = "first_wrong_at")
    private LocalDateTime firstWrongAt;

    @Column(name = "last_wrong_at")
    private LocalDateTime lastWrongAt;

    @Column(name = "last_reviewed_at")
    private LocalDateTime lastReviewedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "modified_at")
    @UpdateTimestamp
    private LocalDateTime modifiedAt;
}
