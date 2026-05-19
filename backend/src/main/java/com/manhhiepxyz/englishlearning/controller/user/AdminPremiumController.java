package com.manhhiepxyz.englishlearning.controller.user;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.entity.payment.Transaction;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.AccountTier;
import com.manhhiepxyz.englishlearning.enums.TransactionStatus;
import com.manhhiepxyz.englishlearning.repository.payment.TransactionRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/premium")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Premium", description = "Admin APIs for premium analytics")
public class AdminPremiumController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @GetMapping("/stats")
    @Operation(summary = "Get premium stats", description = "Get premium user overview statistics")
    public ResponseEntity<CustomApiResponse<Map<String, Object>>> getPremiumStats() {
        List<User> premiumUsers = userRepository.findByAccountTier(AccountTier.PREMIUM);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next7Days = now.plusDays(7);

        long totalUsers = userRepository.count();
        long totalPremiumUsers = premiumUsers.size();
        long totalFreeUsers = Math.max(0, totalUsers - totalPremiumUsers);
        long expiringNext7Days = premiumUsers.stream()
                .filter(user -> user.getPremiumExpireDate() != null
                        && !user.getPremiumExpireDate().isBefore(now)
                        && !user.getPremiumExpireDate().isAfter(next7Days))
                .count();
        long expiredButNotDowngraded = premiumUsers.stream()
                .filter(user -> user.getPremiumExpireDate() != null
                        && user.getPremiumExpireDate().isBefore(now))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalPremiumUsers", totalPremiumUsers);
        stats.put("totalFreeUsers", totalFreeUsers);
        stats.put("expiringNext7Days", expiringNext7Days);
        stats.put("expiredButNotDowngraded", expiredButNotDowngraded);

        return ResponseEntity.ok(CustomApiResponse.success(stats));
    }

    @GetMapping("/revenue")
    @Operation(summary = "Get premium revenue", description = "Get total premium revenue and revenue grouped by package duration")
    public ResponseEntity<CustomApiResponse<Map<String, Object>>> getPremiumRevenue() {
        List<Transaction> successfulTransactions = transactionRepository.findByStatus(TransactionStatus.SUCCESS);
        BigDecimal totalRevenue = successfulTransactions.stream()
                .map(t -> t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> revenueByDuration = new LinkedHashMap<>();
        for (DurationBucket bucket : DurationBucket.values()) {
            revenueByDuration.put(bucket.name(), BigDecimal.ZERO);
        }

        for (Transaction transaction : successfulTransactions) {
            BigDecimal amount = transaction.getAmount() != null ? transaction.getAmount() : BigDecimal.ZERO;
            DurationBucket bucket = DurationBucket.fromDays(transaction.getPremiumDurationDays());
            revenueByDuration.put(bucket.name(), revenueByDuration.get(bucket.name()).add(amount));
        }

        Map<String, Object> revenue = new HashMap<>();
        revenue.put("totalSuccessfulTransactions", successfulTransactions.size());
        revenue.put("totalPremiumRevenue", totalRevenue);
        revenue.put("revenueByDuration", revenueByDuration);

        return ResponseEntity.ok(CustomApiResponse.success(revenue));
    }

    private enum DurationBucket {
        DAYS_30,
        DAYS_180,
        DAYS_365,
        OTHER;

        private static DurationBucket fromDays(Integer days) {
            if (days == null) {
                return OTHER;
            }

            if (days == 30) {
                return DAYS_30;
            }
            if (days == 180) {
                return DAYS_180;
            }
            if (days == 365) {
                return DAYS_365;
            }
            return OTHER;
        }
    }
}
