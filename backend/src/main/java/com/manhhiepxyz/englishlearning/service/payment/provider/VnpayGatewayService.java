package com.manhhiepxyz.englishlearning.service.payment.provider;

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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VnpayGatewayService implements PaymentProviderService {

    private final PaymentGatewayProperties properties;

    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.VNPAY;
    }

    @Override
    public PaymentGatewayInitiationResult createPayment(Transaction transaction, String clientIp) {
        PaymentGatewayProperties.VnpayProperties vnpay = properties.getVnpay();
        validateConfig(vnpay);

        // Dùng timezone GMT+7 (Việt Nam) như VNPay yêu cầu
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnpCreateDate = formatter.format(calendar.getTime());
        calendar.add(Calendar.MINUTE, vnpay.getExpireMinutes());
        String vnpExpireDate = formatter.format(calendar.getTime());

        TreeMap<String, String> params = new TreeMap<>();
        params.put("vnp_Version", vnpay.getVersion());
        params.put("vnp_Command", vnpay.getCommand());
        params.put("vnp_TmnCode", vnpay.getTmnCode());
        params.put("vnp_Amount", toGatewayAmount(transaction.getAmount()));
        params.put("vnp_CurrCode", vnpay.getCurrCode());
        params.put("vnp_TxnRef", transaction.getTransactionCode());
        params.put("vnp_OrderInfo", transaction.getDescription());
        params.put("vnp_OrderType", vnpay.getOrderType());
        params.put("vnp_Locale", vnpay.getLocale());
        params.put("vnp_ReturnUrl", vnpay.getReturnUrl());
        params.put("vnp_IpAddr", clientIp != null ? clientIp : "127.0.0.1");
        params.put("vnp_CreateDate", vnpCreateDate);
        params.put("vnp_ExpireDate", vnpExpireDate);

        // Build query string để ký: key encode, value encode
        String queryUrl = getPaymentURL(params, true);
        // Build hash data: chỉ value encode, key KHÔNG encode
        String hashData = getPaymentURL(params, false);
        String secureHash = hmacSha512(vnpay.getHashSecret(), hashData);

        // Ghép URL cuối cùng (KHÔNG thêm vnp_SecureHashType)
        String paymentUrl = vnpay.getPayUrl() + "?" + queryUrl + "&vnp_SecureHash=" + secureHash;

        log.info("Created VNPAY payment URL for transaction {}", transaction.getTransactionCode());

        return PaymentGatewayInitiationResult.builder()
                .paymentUrl(paymentUrl)
                .build();
    }

    public PaymentGatewayCallbackResult verifyCallback(Map<String, String> rawParams) {
        PaymentGatewayProperties.VnpayProperties vnpay = properties.getVnpay();
        validateConfig(vnpay);

        String secureHash = rawParams.get("vnp_SecureHash");
        if (secureHash == null || secureHash.isBlank()) {
            throw new IllegalArgumentException("Missing VNPAY secure hash");
        }

        TreeMap<String, String> paramsToVerify = new TreeMap<>();
        rawParams.forEach((key, value) -> {
            if (key.startsWith("vnp_")
                    && value != null
                    && !value.isBlank()
                    && !"vnp_SecureHash".equals(key)
                    && !"vnp_SecureHashType".equals(key)) {
                paramsToVerify.put(key, value);
            }
        });

        // Khi verify, hash data dùng key không encode (chỉ value encode)
        String hashData = getPaymentURL(paramsToVerify, false);
        String expectedHash = hmacSha512(vnpay.getHashSecret(), hashData);
        if (!expectedHash.equalsIgnoreCase(secureHash)) {
            throw new IllegalArgumentException("Invalid VNPAY signature");
        }

        return PaymentGatewayCallbackResult.builder()
                .transactionCode(rawParams.get("vnp_TxnRef"))
                .success("00".equals(rawParams.get("vnp_ResponseCode"))
                        && "00".equals(rawParams.get("vnp_TransactionStatus")))
                .gatewayTransactionId(rawParams.get("vnp_TransactionNo"))
                .responseCode(rawParams.get("vnp_ResponseCode"))
                .message(rawParams.getOrDefault("vnp_OrderInfo", "VNPAY callback"))
                .build();
    }

    // ==================== Private Helpers ====================

    /**
     * Build query string theo chuẩn VNPay.
     * encodeKey=true  → dùng khi ghép URL cuối (key + value đều encode)
     * encodeKey=false → dùng khi tính hash (chỉ value encode, key giữ nguyên)
     */
    private String getPaymentURL(Map<String, String> params, boolean encodeKey) {
        return params.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().isEmpty())
                .sorted(Map.Entry.comparingByKey())
                .map(entry ->
                        (encodeKey
                                ? URLEncoder.encode(entry.getKey(), StandardCharsets.US_ASCII)
                                : entry.getKey())
                                + "=" + URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII))
                .collect(Collectors.joining("&"));
    }

    private void validateConfig(PaymentGatewayProperties.VnpayProperties vnpay) {
        if (!vnpay.isEnabled()) {
            throw new IllegalStateException("VNPAY is not enabled");
        }
        if (isBlank(vnpay.getTmnCode()) || isBlank(vnpay.getHashSecret())) {
            throw new IllegalStateException("VNPAY credentials are not configured");
        }
    }

    private String toGatewayAmount(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).toBigIntegerExact().toString();
    }

    private String hmacSha512(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b & 0xff));
            }
            return builder.toString();
        } catch (Exception e) {
            log.error("Unable to sign VNPAY request", e);
            throw new IllegalStateException("Unable to sign VNPAY request", e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
