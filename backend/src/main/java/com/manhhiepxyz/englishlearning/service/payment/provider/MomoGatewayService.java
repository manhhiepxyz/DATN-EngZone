package com.manhhiepxyz.englishlearning.service.payment.provider;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manhhiepxyz.englishlearning.config.PaymentGatewayProperties;
import com.manhhiepxyz.englishlearning.entity.payment.Transaction;
import com.manhhiepxyz.englishlearning.enums.PaymentMethod;
import com.manhhiepxyz.englishlearning.service.payment.model.PaymentGatewayCallbackResult;
import com.manhhiepxyz.englishlearning.service.payment.model.PaymentGatewayInitiationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MomoGatewayService implements PaymentProviderService {

    private final PaymentGatewayProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.MOMO;
    }

    @Override
    public PaymentGatewayInitiationResult createPayment(Transaction transaction, String clientIp) {
        PaymentGatewayProperties.MomoProperties momo = properties.getMomo();
        validateConfig(momo);

        String amount = toGatewayAmount(transaction.getAmount());
        String requestId = transaction.getTransactionCode() + "-" + System.currentTimeMillis();
        String signaturePayload = "accessKey=" + momo.getAccessKey()
                + "&amount=" + amount
                + "&extraData=" + momo.getExtraData()
                + "&ipnUrl=" + momo.getIpnUrl()
                + "&orderId=" + transaction.getTransactionCode()
                + "&orderInfo=" + transaction.getDescription()
                + "&partnerCode=" + momo.getPartnerCode()
                + "&redirectUrl=" + momo.getRedirectUrl()
                + "&requestId=" + requestId
                + "&requestType=" + momo.getRequestType();

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("partnerCode", momo.getPartnerCode());
        requestBody.put("partnerName", momo.getPartnerName());
        requestBody.put("storeId", momo.getStoreId());
        requestBody.put("requestId", requestId);
        requestBody.put("amount", Long.parseLong(amount));
        requestBody.put("orderId", transaction.getTransactionCode());
        requestBody.put("orderInfo", transaction.getDescription());
        requestBody.put("redirectUrl", momo.getRedirectUrl());
        requestBody.put("ipnUrl", momo.getIpnUrl());
        requestBody.put("lang", momo.getLang());
        requestBody.put("requestType", momo.getRequestType());
        requestBody.put("autoCapture", momo.isAutoCapture());
        requestBody.put("extraData", momo.getExtraData());
        requestBody.put("signature", hmacSha256(momo.getSecretKey(), signaturePayload));

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(momo.getEndpoint()))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("MoMo create payment failed with HTTP " + response.statusCode());
            }

            Map<String, Object> payload = objectMapper.readValue(response.body(), new TypeReference<>() {
            });
            int resultCode = ((Number) payload.getOrDefault("resultCode", -1)).intValue();
            if (resultCode != 0) {
                throw new IllegalStateException("MoMo create payment failed: " + payload.get("message"));
            }

            return PaymentGatewayInitiationResult.builder()
                    .paymentUrl((String) payload.get("payUrl"))
                    .deeplink((String) payload.get("deeplink"))
                    .qrCodeUrl((String) payload.get("qrCodeUrl"))
                    .build();
        } catch (Exception e) {
            log.error("Unable to create MoMo payment for transaction {}", transaction.getTransactionCode(), e);
            throw new IllegalStateException("Unable to create MoMo payment", e);
        }
    }

    public PaymentGatewayCallbackResult verifyIpn(Map<String, Object> payload) {
        PaymentGatewayProperties.MomoProperties momo = properties.getMomo();
        validateConfig(momo);

        String providedSignature = stringValue(payload.get("signature"));
        if (providedSignature.isBlank()) {
            throw new IllegalArgumentException("Missing MoMo signature");
        }

        String signaturePayload = "accessKey=" + momo.getAccessKey()
                + "&amount=" + stringValue(payload.get("amount"))
                + "&extraData=" + stringValue(payload.get("extraData"))
                + "&message=" + stringValue(payload.get("message"))
                + "&orderId=" + stringValue(payload.get("orderId"))
                + "&orderInfo=" + stringValue(payload.get("orderInfo"))
                + "&orderType=" + stringValue(payload.get("orderType"))
                + "&partnerCode=" + stringValue(payload.get("partnerCode"))
                + "&payType=" + stringValue(payload.get("payType"))
                + "&requestId=" + stringValue(payload.get("requestId"))
                + "&responseTime=" + stringValue(payload.get("responseTime"))
                + "&resultCode=" + stringValue(payload.get("resultCode"))
                + "&transId=" + stringValue(payload.get("transId"));

        String expectedSignature = hmacSha256(momo.getSecretKey(), signaturePayload);
        if (!expectedSignature.equals(providedSignature)) {
            throw new IllegalArgumentException("Invalid MoMo signature");
        }

        int resultCode = Integer.parseInt(stringValue(payload.get("resultCode")));
        return PaymentGatewayCallbackResult.builder()
                .transactionCode(stringValue(payload.get("orderId")))
                .success(resultCode == 0)
                .gatewayTransactionId(stringValue(payload.get("transId")))
                .responseCode(String.valueOf(resultCode))
                .message(stringValue(payload.get("message")))
                .build();
    }

    private void validateConfig(PaymentGatewayProperties.MomoProperties momo) {
        if (!momo.isEnabled()) {
            throw new IllegalStateException("MoMo is not enabled");
        }
        if (isBlank(momo.getPartnerCode()) || isBlank(momo.getAccessKey()) || isBlank(momo.getSecretKey())) {
            throw new IllegalStateException("MoMo credentials are not configured");
        }
    }

    private String toGatewayAmount(BigDecimal amount) {
        return amount.toBigIntegerExact().toString();
    }

    private String hmacSha256(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte value : hash) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (Exception e) {
            log.error("Unable to sign MoMo payload", e);
            throw new IllegalStateException("Unable to sign MoMo payload", e);
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
