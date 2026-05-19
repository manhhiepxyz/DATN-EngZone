package com.manhhiepxyz.englishlearning.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "payment")
@Data
public class PaymentGatewayProperties {

    private int defaultPremiumDurationDays = 30;
    private String frontendReturnUrl = "http://localhost:5173/user/upgrade";
    private VnpayProperties vnpay = new VnpayProperties();

    @Data
    public static class VnpayProperties {
        private boolean enabled;
        private String tmnCode;
        private String hashSecret;
        private String payUrl = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
        private String returnUrl = "http://localhost:5173/user/upgrade";
        private String ipnUrl = "http://localhost:8980/api/payments/callback/vnpay/ipn";
        private String version = "2.1.0";
        private String command = "pay";
        private String currCode = "VND";
        private String locale = "vn";
        private String orderType = "other";
        private int expireMinutes = 15;
    }


}
