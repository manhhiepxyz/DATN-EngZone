package com.manhhiepxyz.englishlearning.dto.payment.response;

import com.manhhiepxyz.englishlearning.enums.TransactionStatus;
import com.manhhiepxyz.englishlearning.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Transaction response DTO")
public class TransactionDto {

    @Schema(description = "Transaction ID", example = "1")
    private Long id;

    @Schema(description = "Transaction code", example = "TXN_A1B2C3D4E5F6G7H8")
    private String transactionCode;

    @Schema(description = "User ID")
    private Long userId;

    @Schema(description = "Username of the user")
    private String username;

    @Schema(description = "Email of the user")
    private String email;

    @Schema(description = "Transaction amount")
    private BigDecimal amount;

    @Schema(description = "Transaction status")
    private TransactionStatus status;

    @Schema(description = "Payment method")
    private PaymentMethod paymentMethod;

    @Schema(description = "Transaction description")
    private String description;

    @Schema(description = "Premium duration in days")
    private Integer premiumDurationDays;

    @Schema(description = "Created date")
    private LocalDateTime createdAt;

    @Schema(description = "Completed date")
    private LocalDateTime completedAt;
}
