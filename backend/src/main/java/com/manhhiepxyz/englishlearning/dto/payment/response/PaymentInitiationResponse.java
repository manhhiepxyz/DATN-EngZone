package com.manhhiepxyz.englishlearning.dto.payment.response;

import com.manhhiepxyz.englishlearning.enums.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payment initiation response")
public class PaymentInitiationResponse {

    @Schema(description = "Created transaction")
    private TransactionDto transaction;

    @Schema(description = "Selected payment method")
    private PaymentMethod paymentMethod;

    @Schema(description = "Gateway checkout URL")
    private String paymentUrl;

    @Schema(description = "Gateway deeplink if supported")
    private String deeplink;

    @Schema(description = "Gateway QR code data if supported")
    private String qrCodeUrl;

    @Schema(description = "When the payment link expires")
    private LocalDateTime expiresAt;
}
