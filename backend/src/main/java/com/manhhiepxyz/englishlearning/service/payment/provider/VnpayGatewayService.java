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

        // Dùng timezone Asia/Ho_Chi_Minh như VNPay yêu cầu
        TimeZone vietnamTimeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        formatter.setTimeZone(vietnamTimeZone);

        Calendar calendar = Calendar.getInstance(vietnamTimeZone);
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
        params.put("vnp_OrderInfo", transaction.getTransactionCode());
        params.put("vnp_OrderType", vnpay.getOrderType() != null ? vnpay.getOrderType() : "190000"); // Default to Education
        params.put("vnp_Locale", vnpay.getLocale() != null ? vnpay.getLocale() : "vn");
        params.put("vnp_ReturnUrl", vnpay.getReturnUrl());
        params.put("vnp_IpAddr", (clientIp == null || clientIp.contains(":") || clientIp.equals("0:0:0:0:0:0:0:1")) ? "127.0.0.1" : clientIp);
        params.put("vnp_CreateDate", vnpCreateDate);
        params.put("vnp_ExpireDate", vnpExpireDate);

        // Build query string để redirect (Key & Value đều encode)
        String queryUrl = getPaymentURL(params, true, true);
        
        // Build hash data (Chuẩn 2.1.0: Key giữ nguyên, Value PHẢI encode UTF-8 và thay + bằng %20)
        String hashData = getPaymentURL(params, false, true);
        String secureHash = hmacSha512(vnpay.getHashSecret(), hashData).toUpperCase();

        // Ghép URL cuối cùng
        String paymentUrl = vnpay.getPayUrl() + "?" + queryUrl + "&vnp_SecureHash=" + secureHash;

        log.info("Created VNPAY payment URL for transaction: {}, IP: {}", transaction.getTransactionCode(), params.get("vnp_IpAddr"));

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

        // Khi verify callback từ VNPay, các tham số cần được encode lại (chuẩn 2.1.0)
        String hashData = getPaymentURL(paramsToVerify, false, true);
        String expectedHash = hmacSha512(vnpay.getHashSecret(), hashData);
        
        log.info("VNPAY Verification (Standard) - Transaction: {}, Expected: {}, Got: {}", 
                rawParams.get("vnp_TxnRef"), expectedHash, secureHash);

        // Fallback: Một số môi trường VNPay cũ dùng dấu + thay vì %20 cho khoảng trắng trong chữ ký
        if (!expectedHash.equalsIgnoreCase(secureHash)) {
            String hashDataFallback = getPaymentURL(paramsToVerify, false, true, true);
            String expectedHashFallback = hmacSha512(vnpay.getHashSecret(), hashDataFallback);
            
            if (expectedHashFallback.equalsIgnoreCase(secureHash)) {
                log.info("VNPAY Verification (Fallback) - Success with + encoding");
            } else {
                log.error("VNPAY signature mismatch. Standard data: {}, Fallback data: {}", hashData, hashDataFallback);
                throw new IllegalArgumentException("Invalid VNPAY signature");
            }
        }

        BigDecimal amount = null;
        if (rawParams.containsKey("vnp_Amount")) {
            amount = new BigDecimal(rawParams.get("vnp_Amount")).divide(BigDecimal.valueOf(100));
        }

        return PaymentGatewayCallbackResult.builder()
                .transactionCode(rawParams.get("vnp_TxnRef"))
                .amount(amount)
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
     * encodeValue=true  → dùng khi ghép URL redirect
     * encodeValue=false → dùng khi tính hash (với bản 2.1.0 mới nhất)
     */
    private String getPaymentURL(Map<String, String> params, boolean encodeKey, boolean encodeValue) {
        return getPaymentURL(params, encodeKey, encodeValue, false);
    }

    private String getPaymentURL(Map<String, String> params, boolean encodeKey, boolean encodeValue, boolean usePlusForSpace) {
        return params.entrySet().stream()
                .filter(entry -> entry.getKey() != null && entry.getValue() != null && !entry.getValue().isBlank())
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    String key = entry.getKey();
                    if (encodeKey) {
                        key = URLEncoder.encode(key, StandardCharsets.UTF_8).replace("+", "%20");
                    }
                    
                    String value = entry.getValue();
                    if (encodeValue) {
                        String encoded = URLEncoder.encode(value, StandardCharsets.UTF_8);
                        value = usePlusForSpace ? encoded : encoded.replace("+", "%20");
                    }
                    
                    return key + "=" + value;
                })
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
        return amount.multiply(BigDecimal.valueOf(100)).setScale(0, java.math.RoundingMode.HALF_UP).toBigInteger().toString();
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
