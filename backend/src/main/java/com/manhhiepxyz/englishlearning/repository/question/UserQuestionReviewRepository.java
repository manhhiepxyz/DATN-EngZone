package com.manhhiepxyz.englishlearning.repository.question;

import com.manhhiepxyz.englishlearning.entity.question.UserQuestionReview;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.WrongAnswerReviewStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserQuestionReviewRepository extends JpaRepository<UserQuestionReview, Long> {

    Optional<UserQuestionReview> findByUser_IdAndQuestion_Id(Long userId, Long questionId);

    Optional<UserQuestionReview> findByIdAndUser_Id(Long id, Long userId);

    @EntityGraph(attributePaths = { "question" })
    List<UserQuestionReview> findByUser_IdAndStatusOrderByFirstWrongAtAscIdAsc(Long userId,
            WrongAnswerReviewStatus status);

    @EntityGraph(attributePaths = { "question" })
    List<UserQuestionReview> findByUser_IdAndStatusAndModuleTypeOrderByFirstWrongAtAscIdAsc(Long userId,
            WrongAnswerReviewStatus status, ModuleType moduleType);

    long countByUser_IdAndStatus(Long userId, WrongAnswerReviewStatus status);

    long countByUser_IdAndStatusAndModuleType(Long userId, WrongAnswerReviewStatus status, ModuleType moduleType);

    @Query("""
            select r.moduleType, count(r)
            from UserQuestionReview r
            where r.user.id = :userId and r.status = :status
            group by r.moduleType
            """)
    List<Object[]> countPendingByModule(@Param("userId") Long userId,
            @Param("status") WrongAnswerReviewStatus status);

    @EntityGraph(attributePaths = { "question" })
    @Query("""
            select r from UserQuestionReview r
            where r.user.id = :userId and r.status = :status and r.moduleType = :moduleType
            order by r.firstWrongAt asc, r.id asc
            """)
    List<UserQuestionReview> findPendingByModulePaginated(@Param("userId") Long userId,
            @Param("status") WrongAnswerReviewStatus status,
            @Param("moduleType") ModuleType moduleType,
            org.springframework.data.domain.Pageable pageable);

    @Query("""
            select r.moduleType, r.status, count(r)
            from UserQuestionReview r
            where r.user.id = :userId and r.moduleType = :moduleType
            group by r.moduleType, r.status
            """)
    List<Object[]> countByModuleAndStatus(@Param("userId") Long userId, @Param("moduleType") ModuleType moduleType);

    @EntityGraph(attributePaths = { "question" })
    @Query("""
            select r from UserQuestionReview r
            where r.user.id = :userId 
            and r.status = 'PENDING'
            and (:moduleType is null or r.moduleType = :moduleType)
            order by r.wrongCount desc, r.masteryLevel asc, r.lastWrongAt desc
            """)
    List<UserQuestionReview> findTopPendingForReview(
            @Param("userId") Long userId,
            @Param("moduleType") ModuleType moduleType,
            org.springframework.data.domain.Pageable pageable);

    @org.springframework.data.jpa.repository.Modifying
    @Query("DELETE FROM UserQuestionReview r WHERE r.parentType = :parentType AND r.parentId = :parentId")
    void deleteAllByParent(@Param("parentType") com.manhhiepxyz.englishlearning.enums.ParentType parentType, @Param("parentId") Long parentId);
}
