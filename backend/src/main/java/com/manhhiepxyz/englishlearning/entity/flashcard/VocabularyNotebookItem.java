package com.manhhiepxyz.englishlearning.entity.flashcard;

import com.manhhiepxyz.englishlearning.entity.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "vocabulary_notebook_items",
        indexes = {
                @Index(name = "idx_vocab_notebook_user_active", columnList = "user_id, is_active"),
                @Index(name = "idx_vocab_notebook_topic_active", columnList = "topic_id, is_active"),
                @Index(name = "idx_vocab_notebook_word", columnList = "english_word")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VocabularyNotebookItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id")
    private FlashcardTopic topic;

    @Column(name = "english_word", nullable = false, length = 150)
    private String englishWord;

    @Column(name = "vietnamese_meaning", nullable = false, length = 500)
    private String vietnameseMeaning;

    @Column(name = "pronunciation", length = 120)
    private String pronunciation;

    @Column(name = "example_sentence", length = 1000)
    private String exampleSentence;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "modified_at")
    @UpdateTimestamp
    private LocalDateTime modifiedAt;
}
