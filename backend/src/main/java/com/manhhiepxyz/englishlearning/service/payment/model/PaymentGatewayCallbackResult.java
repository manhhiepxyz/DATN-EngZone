package com.manhhiepxyz.englishlearning.service.payment.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentGatewayCallbackResult {
    private String transactionCode;
    private java.math.BigDecimal amount;
    private boolean success;
    private String gatewayTransactionId;
    private String responseCode;
    private String message;
}
