package com.manhhiepxyz.englishlearning.repository.payment;

import com.manhhiepxyz.englishlearning.entity.payment.Transaction;
import com.manhhiepxyz.englishlearning.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t JOIN FETCH t.user ORDER BY t.createdAt DESC")
    List<Transaction> findAllWithUser();

    @Query("SELECT t FROM Transaction t JOIN FETCH t.user WHERE " +
           "(:transactionCode IS NULL OR LOWER(t.transactionCode) LIKE LOWER(CONCAT('%', :transactionCode, '%'))) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:startDate IS NULL OR t.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR t.createdAt <= :endDate) " +
           "ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsFilteredList(
            @Param("transactionCode") String transactionCode,
            @Param("status") TransactionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.user WHERE t.id = :id")
    Optional<Transaction> findByIdWithUser(@Param("id") Long id);

    // Find transaction by transaction code
    @Query("SELECT t FROM Transaction t JOIN FETCH t.user WHERE t.transactionCode = :transactionCode")
    Optional<Transaction> findByTransactionCodeWithUser(@Param("transactionCode") String transactionCode);

    Optional<Transaction> findByTransactionCode(String transactionCode);

    // Find transaction by transaction code and owner
    Optional<Transaction> findByTransactionCodeAndUserId(String transactionCode, Long userId);

    // Find all transactions by user ID
    @Query("SELECT t FROM Transaction t JOIN FETCH t.user WHERE t.user.id = :userId")
    List<Transaction> findByUserId(@Param("userId") Long userId);

    // Find all transactions by user ID ordered by latest first
    @Query("SELECT t FROM Transaction t JOIN FETCH t.user WHERE t.user.id = :userId ORDER BY t.createdAt DESC")
    List<Transaction> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    // Find transactions by user ID with pagination
    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    // Find transactions by status
    @Query("SELECT t FROM Transaction t JOIN FETCH t.user WHERE t.status = :status")
    List<Transaction> findByStatus(@Param("status") TransactionStatus status);

    // Find transactions by status and user ID
    List<Transaction> findByStatusAndUserId(TransactionStatus status, Long userId);

    // Find successful transactions for a user
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.status = com.manhhiepxyz.englishlearning.enums.TransactionStatus.SUCCESS")
    List<Transaction> findSuccessfulTransactionsByUserId(@Param("userId") Long userId);

    // Admin: Find all transactions with pagination
    @   EntityGraph(attributePaths = {"user"})
    @Query("SELECT t FROM Transaction t")
    Page<Transaction> findAllTransactionsPage(Pageable pageable);

    // Admin: Count transactions by status
    long countByStatus(TransactionStatus status);

    // Find transactions created within a date range
    @Query("SELECT t FROM Transaction t JOIN FETCH t.user WHERE t.createdAt BETWEEN :startDate AND :endDate ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);

    // Find transactions by user and status
    Page<Transaction> findByUserIdAndStatus(Long userId, TransactionStatus status, Pageable pageable);

    // Admin: Filtered search
    @EntityGraph(attributePaths = {"user"})
    @Query("SELECT t FROM Transaction t WHERE " +
           "(:transactionCode IS NULL OR LOWER(t.transactionCode) LIKE LOWER(CONCAT('%', :transactionCode, '%'))) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:startDate IS NULL OR t.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR t.createdAt <= :endDate)")
    Page<Transaction> findAllFiltered(
            @Param("transactionCode") String transactionCode,
            @Param("status") TransactionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query("SELECT t.status, COUNT(t), SUM(t.amount) " +
           "FROM Transaction t WHERE " +
           "(:transactionCode IS NULL OR LOWER(t.transactionCode) LIKE LOWER(CONCAT('%', :transactionCode, '%'))) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:startDate IS NULL OR t.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR t.createdAt <= :endDate) " +
           "GROUP BY t.status")
    List<Object[]> getTransactionStatistics(
            @Param("transactionCode") String transactionCode,
            @Param("status") TransactionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
