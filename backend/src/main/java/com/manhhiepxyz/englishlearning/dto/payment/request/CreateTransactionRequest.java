package com.manhhiepxyz.englishlearning.dto.payment.request;

import com.manhhiepxyz.englishlearning.enums.PaymentMethod;
import com.manhhiepxyz.englishlearning.enums.PremiumPackageType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a transaction")
public class CreateTransactionRequest {

    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Schema(description = "Transaction amount (legacy fallback when packageType is omitted)", example = "99000")
    private BigDecimal amount;

    @Schema(description = "Premium package type (recommended)", example = "MONTH_1")
    private PremiumPackageType packageType;

    @NotNull(message = "Payment method is required")
    @Schema(description = "Payment method (VNPAY, MOMO)", example = "VNPAY")
    private PaymentMethod paymentMethod;

    @Schema(description = "Premium duration in days", example = "30")
    private Integer premiumDurationDays;
}
