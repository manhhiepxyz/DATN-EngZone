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
    private final com.manhhiepxyz.englishlearning.service.payment.PaymentService paymentService;
    private final com.manhhiepxyz.englishlearning.service.question.ExcelExportService excelExportService;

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
             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Pageable pageable = PageRequest.of(page, size, Sort.by(
            new Sort.Order(direction, sortBy),
            new Sort.Order(direction, "id")
        ));

        Page<Transaction> transactions;
        if (transactionCode != null || status != null || startDate != null || endDate != null) {
            transactions = transactionRepository.findAllFiltered(transactionCode, status, startDate, endDate, pageable);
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
     * Export transactions to Excel file
     * GET /api/admin/transactions/export
     */
    @GetMapping("/export")
    @Operation(summary = "Export transactions to Excel", description = "Download an Excel file containing filtered transactions")
    public ResponseEntity<?> exportTransactionsToExcel(
            @RequestParam(required = false) String transactionCode,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<Transaction> transactions = transactionRepository.findTransactionsFilteredList(
                    transactionCode, status, startDate, endDate);
            java.io.ByteArrayInputStream in = excelExportService.exportTransactionsToExcel(transactions);

            org.springframework.core.io.InputStreamResource file = new org.springframework.core.io.InputStreamResource(in);
            String filename = "transactions_" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(org.springframework.http.MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(file);
        } catch (java.io.IOException e) {
            log.error("Error exporting transactions to Excel", e);
            return ResponseEntity.internalServerError().body(CustomApiResponse.error(500, "Could not generate Excel file"));
        }
    }

    /**
     * Get transaction statistics
     * GET /api/admin/transactions/stats
     */
    /**
     * Update transaction status manually (Admin only)
     * PATCH /api/admin/transactions/{id}/status?status=SUCCESS
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update transaction status manually", description = "Manually update the status of a transaction (e.g., mark as SUCCESS or FAILED)")
    public ResponseEntity<CustomApiResponse<TransactionDto>> updateTransactionStatus(
            @PathVariable Long id,
            @RequestParam TransactionStatus status) {
        
        var transactionOpt = transactionRepository.findByIdWithUser(id);
        if (transactionOpt.isEmpty()) {
            return ResponseEntity.ok(CustomApiResponse.notFound("Transaction not found"));
        }

        Transaction transaction = transactionOpt.get();
        
        // Use PaymentService to handle the logic (upgrading user, etc.)
        Transaction updated;
        if (status == TransactionStatus.SUCCESS) {
            updated = paymentService.processSuccessfulTransaction(transaction.getTransactionCode());
        } else if (status == TransactionStatus.FAILED) {
            updated = paymentService.processFailedTransaction(transaction.getTransactionCode());
        } else {
            transaction.setStatus(status);
            updated = transactionRepository.save(transaction);
        }

        return ResponseEntity.ok(CustomApiResponse.success(mapToDto(updated)));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get transaction statistics", description = "Get statistics about transactions with optional filters")
    public ResponseEntity<CustomApiResponse<Map<String, Object>>> getStatistics(
            @RequestParam(required = false) String transactionCode,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        Map<String, Object> stats = new HashMap<>();

        List<Object[]> results = transactionRepository.getTransactionStatistics(transactionCode, status, startDate, endDate);

        long totalCount = 0;
        long successfulCount = 0;
        long pendingCount = 0;
        long failedCount = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Object[] row : results) {
            TransactionStatus stat = (TransactionStatus) row[0];
            long count = row[1] != null ? ((Number) row[1]).longValue() : 0L;
            BigDecimal amount = row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO;

            totalCount += count;
            if (stat == TransactionStatus.SUCCESS) {
                successfulCount += count;
                totalRevenue = totalRevenue.add(amount);
            } else if (stat == TransactionStatus.PENDING) {
                pendingCount += count;
            } else if (stat == TransactionStatus.FAILED) {
                failedCount += count;
            }
        }

        stats.put("totalTransactions", totalCount);
        stats.put("successfulTransactions", successfulCount);
        stats.put("pendingTransactions", pendingCount);
        stats.put("failedTransactions", failedCount);
        stats.put("totalRevenue", totalRevenue);
        stats.put("successRate", totalCount > 0 ? (double) successfulCount / totalCount * 100 : 0);
        
        stats.put("averageTransactionAmount", totalCount > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalCount), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO);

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
