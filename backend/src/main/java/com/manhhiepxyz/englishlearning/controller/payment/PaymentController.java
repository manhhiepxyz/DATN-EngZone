package com.manhhiepxyz.englishlearning.controller.payment;

import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.dto.payment.request.CreateTransactionRequest;
import com.manhhiepxyz.englishlearning.dto.payment.response.PaymentInitiationResponse;
import com.manhhiepxyz.englishlearning.dto.payment.response.PremiumPackageDto;
import com.manhhiepxyz.englishlearning.dto.payment.response.TransactionDto;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.security.UserPrincipal;
import com.manhhiepxyz.englishlearning.service.payment.PaymentService;
import com.manhhiepxyz.englishlearning.service.payment.model.PaymentGatewayCallbackResult;
import com.manhhiepxyz.englishlearning.service.payment.provider.MomoGatewayService;
import com.manhhiepxyz.englishlearning.service.payment.provider.VnpayGatewayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Payment", description = "Payment and transaction management endpoints")
public class PaymentController {

    private final PaymentService paymentService;
    private final VnpayGatewayService vnpayGatewayService;
    private final MomoGatewayService momoGatewayService;

    // ===================== PUBLIC =====================

    @GetMapping("/packages")
    @Operation(summary = "Get premium packages")
    public ResponseEntity<CustomApiResponse<List<PremiumPackageDto>>> getPackages() {
        return ResponseEntity.ok(CustomApiResponse.success(paymentService.getPremiumPackages()));
    }

    // ===================== USER =====================

    @PostMapping("/transactions")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create transaction", description = "Tạo giao dịch và nhận payment URL")
    public ResponseEntity<CustomApiResponse<PaymentInitiationResponse>> createTransaction(
            @Valid @RequestBody CreateTransactionRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {

        log.info("Creating payment transaction for userId: {}", currentUser.getId());
        PaymentInitiationResponse response = paymentService.initiatePayment(
                currentUser.getId(),
                request,
                resolveClientIp(httpRequest));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CustomApiResponse.created(response, "Transaction created successfully"));
    }

    @GetMapping("/transactions/{transactionCode}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get transaction by code")
    public ResponseEntity<CustomApiResponse<TransactionDto>> getTransaction(
            @PathVariable String transactionCode,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TransactionDto dto = paymentService.getUserTransactionDto(transactionCode, currentUser.getId());
        return ResponseEntity.ok(CustomApiResponse.success(dto));
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get my transactions")
    public ResponseEntity<CustomApiResponse<List<TransactionDto>>> getMyTransactions(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<TransactionDto> dtos = paymentService.getUserTransactions(currentUser.getId());
        return ResponseEntity.ok(CustomApiResponse.success(dtos));
    }

    // ===================== GATEWAY CALLBACKS (IPN) =====================

    @GetMapping("/callback/vnpay/ipn")
    @Operation(summary = "VNPAY IPN callback", description = "Server-to-server callback từ VNPAY")
    public ResponseEntity<Map<String, String>> handleVnpayIpn(@RequestParam Map<String, String> params) {
        try {
            PaymentGatewayCallbackResult callback = vnpayGatewayService.verifyCallback(params);
            paymentService.processGatewayCallback(callback);
            return ResponseEntity.ok(ipnResponse("00", "Confirm Success"));
        } catch (ResourceNotFoundException e) {
            log.warn("VNPAY IPN - transaction not found: {}", e.getMessage());
            return ResponseEntity.ok(ipnResponse("01", "Order not Found"));
        } catch (IllegalArgumentException e) {
            log.warn("VNPAY IPN - invalid signature: {}", e.getMessage());
            return ResponseEntity.ok(ipnResponse("97", "Invalid signature"));
        } catch (Exception e) {
            log.error("VNPAY IPN - unexpected error", e);
            return ResponseEntity.ok(ipnResponse("99", "Unknown error"));
        }
    }

    @PostMapping("/callback/momo/ipn")
    @Operation(summary = "MoMo IPN callback", description = "Server-to-server callback từ MoMo")
    public ResponseEntity<Void> handleMomoIpn(@RequestBody Map<String, Object> payload) {
        try {
            PaymentGatewayCallbackResult callback = momoGatewayService.verifyIpn(payload);
            paymentService.processGatewayCallback(callback);
        } catch (Exception e) {
            log.error("MoMo IPN error", e);
        }
        return ResponseEntity.noContent().build();
    }

    // ===================== ADMIN MANUAL OVERRIDE =====================

    @PostMapping("/callback/success")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: manual payment success")
    public ResponseEntity<CustomApiResponse<Void>> manualSuccess(
            @RequestParam String transactionCode,
            @RequestParam(defaultValue = "30") int premiumDurationDays) {

        try {
            paymentService.processSuccessfulTransaction(transactionCode, premiumDurationDays);
            log.info("Manual payment success: {}", transactionCode);
            return ResponseEntity.ok(CustomApiResponse.success(null, "Payment processed successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(CustomApiResponse.badRequest(e.getMessage()));
        } catch (Exception e) {
            log.error("Error processing manual payment success", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CustomApiResponse.error(500, "Error processing payment"));
        }
    }

    @PostMapping("/callback/failed")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: manual payment failure")
    public ResponseEntity<CustomApiResponse<Void>> manualFailed(@RequestParam String transactionCode) {
        try {
            paymentService.processFailedTransaction(transactionCode);
            log.info("Manual payment failure: {}", transactionCode);
            return ResponseEntity.ok(CustomApiResponse.success(null, "Payment failure recorded"));
        } catch (Exception e) {
            log.error("Error processing manual payment failure", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(CustomApiResponse.error(500, "Error processing payment failure"));
        }
    }

    // ===================== Private helpers =====================

    private Map<String, String> ipnResponse(String rspCode, String message) {
        return Map.of("RspCode", rspCode, "Message", message);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }
        return request.getRemoteAddr();
    }
}
