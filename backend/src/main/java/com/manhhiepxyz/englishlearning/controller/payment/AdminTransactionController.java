package com.manhhiepxyz.englishlearning.controller.payment;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.PaginatedResponse;
import com.manhhiepxyz.englishlearning.dto.payment.response.TransactionDto;
import com.manhhiepxyz.englishlearning.entity.payment.Transaction;
import com.manhhiepxyz.englishlearning.enums.PaymentMethod;
import com.manhhiepxyz.englishlearning.enums.TransactionStatus;
import com.manhhiepxyz.englishlearning.repository.payment.TransactionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/transactions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
@Tag(name = "Admin - Transactions", description = "Admin APIs for managing transactions and payments")
public class AdminTransactionController {

    private final TransactionRepository transactionRepository;

    /**
     * Get all transactions with pagination
     * GET /api/admin/transactions?page=0&size=20
     */
    @GetMapping
    @Operation(summary = "Get all transactions", description = "Get all transactions with pagination and sorting")
    public ResponseEntity<CustomApiResponse<PaginatedResponse<TransactionDto>>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection,
             @RequestParam(required = false) String transactionCode,
             @RequestParam(required = false) TransactionStatus status,
             @RequestParam(required = false) String paymentMethod,
             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<Transaction> transactions;
        if (transactionCode != null || status != null || paymentMethod != null || startDate != null || endDate != null) {
            transactions = transactionRepository.findAllFiltered(transactionCode, status, paymentMethod, startDate, endDate, pageable);
        } else {
            transactions = transactionRepository.findAllTransactionsPage(pageable);
        }

        List<TransactionDto> dtos = transactions.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        PaginatedResponse<TransactionDto> response = PaginatedResponse.<TransactionDto>builder()
                .content(dtos)
                .page(page + 1)
                .size(size)
                .totalElements(transactions.getTotalElements())
                .totalPages(transactions.getTotalPages())
                .last(transactions.isLast())
                .build();

        return ResponseEntity.ok(CustomApiResponse.success(response));
    }

    /**
     * Get transaction by ID
     * GET /api/admin/transactions/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get transaction details", description = "Get transaction details by ID")
    public ResponseEntity<CustomApiResponse<TransactionDto>> getTransactionById(@PathVariable Long id) {
        var transaction = transactionRepository.findByIdWithUser(id);
        if (transaction.isEmpty()) {
            return ResponseEntity.ok(CustomApiResponse.notFound("Transaction not found"));
        }

        return ResponseEntity.ok(CustomApiResponse.success(mapToDto(transaction.get())));
    }

    /**
     * Get transactions by user ID
     * GET /api/admin/transactions/user/{userId}
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user transactions", description = "Get all transactions for a specific user")
    public ResponseEntity<CustomApiResponse<List<TransactionDto>>> getTransactionsByUserId(
            @PathVariable Long userId) {

        List<Transaction> transactions = transactionRepository.findByUserId(userId);
        List<TransactionDto> dtos = transactions.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(CustomApiResponse.success(dtos));
    }

    /**
     * Get transactions by status
     * GET /api/admin/transactions/status/{status}
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Get transactions by status", description = "Get all transactions with a specific status")
    public ResponseEntity<CustomApiResponse<List<TransactionDto>>> getTransactionsByStatus(
            @PathVariable TransactionStatus status) {

        List<Transaction> transactions = transactionRepository.findByStatus(status);
        List<TransactionDto> dtos = transactions.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(CustomApiResponse.success(dtos));
    }

    /**
     * Get transaction statistics
     * GET /api/admin/transactions/stats
     */
    @GetMapping("/stats")
    @Operation(summary = "Get transaction statistics", description = "Get statistics about transactions")
    public ResponseEntity<CustomApiResponse<Map<String, Object>>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        long totalTransactions = transactionRepository.count();
        long successfulTransactions = transactionRepository.countByStatus(TransactionStatus.SUCCESS);
        long pendingTransactions = transactionRepository.countByStatus(TransactionStatus.PENDING);
        long failedTransactions = transactionRepository.countByStatus(TransactionStatus.FAILED);

        stats.put("totalTransactions", totalTransactions);
        stats.put("successfulTransactions", successfulTransactions);
        stats.put("pendingTransactions", pendingTransactions);
        stats.put("failedTransactions", failedTransactions);
        stats.put("successRate", totalTransactions > 0 ? (double) successfulTransactions / totalTransactions * 100 : 0);

        return ResponseEntity.ok(CustomApiResponse.success(stats));
    }

    /**
     * Get transactions within a date range
     * GET /api/admin/transactions/date-range?startDate=2025-01-01&endDate=2025-12-31
     */
    @GetMapping("/date-range")
    @Operation(summary = "Get transactions by date range", description = "Get transactions within a specific date range")
    public ResponseEntity<CustomApiResponse<List<TransactionDto>>> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        List<Transaction> transactions = transactionRepository.findTransactionsBetweenDates(startDate, endDate);
        List<TransactionDto> dtos = transactions.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(CustomApiResponse.success(dtos));
    }

    /**
     * Export transaction statistics
     * GET /api/admin/transactions/export
     */
    @GetMapping("/export")
    @Operation(summary = "Export transaction data", description = "Export all transactions for analysis")
    public ResponseEntity<CustomApiResponse<Map<String, Object>>> exportTransactions() {
        Map<String, Object> exportData = new HashMap<>();

        long totalTransactions = transactionRepository.count();
        long successfulTransactions = transactionRepository.countByStatus(TransactionStatus.SUCCESS);

        // Calculate total revenue from successful transactions
        List<Transaction> successfulTxns = transactionRepository.findByStatus(TransactionStatus.SUCCESS);
        BigDecimal totalRevenue = successfulTxns.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        exportData.put("exportDate", LocalDateTime.now());
        exportData.put("totalTransactions", totalTransactions);
        exportData.put("successfulTransactions", successfulTransactions);
        exportData.put("totalRevenue", totalRevenue);
        exportData.put("averageTransactionAmount", totalTransactions > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalTransactions))
                : BigDecimal.ZERO);

        return ResponseEntity.ok(CustomApiResponse.success(exportData));
    }

    private TransactionDto mapToDto(Transaction transaction) {
        return TransactionDto.builder()
                .id(transaction.getId())
                .transactionCode(transaction.getTransactionCode())
                .userId(transaction.getUser() != null ? transaction.getUser().getId() : null)
                .username(transaction.getUser() != null ? transaction.getUser().getUsername() : "N/A")
                .email(transaction.getUser() != null ? transaction.getUser().getEmail() : "N/A")
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .paymentMethod(transaction.getPaymentMethod())
                .description(transaction.getDescription())
                .premiumDurationDays(transaction.getPremiumDurationDays())
                .createdAt(transaction.getCreatedAt())
                .completedAt(transaction.getCompletedAt())
                .build();
    }
}
