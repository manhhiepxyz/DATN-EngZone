package com.manhhiepxyz.englishlearning.service.payment.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentGatewayInitiationResult {
    private String paymentUrl;
    private String deeplink;
    private String qrCodeUrl;
    private LocalDateTime expiresAt;
}
