package com.manhhiepxyz.englishlearning.service.payment;

import com.manhhiepxyz.englishlearning.config.PaymentGatewayProperties;
import com.manhhiepxyz.englishlearning.dto.payment.request.CreateTransactionRequest;
import com.manhhiepxyz.englishlearning.dto.payment.response.PaymentInitiationResponse;
import com.manhhiepxyz.englishlearning.dto.payment.response.PremiumPackageDto;
import com.manhhiepxyz.englishlearning.dto.payment.response.TransactionDto;
import com.manhhiepxyz.englishlearning.entity.payment.Transaction;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.AccountTier;
import com.manhhiepxyz.englishlearning.enums.PaymentMethod;
import com.manhhiepxyz.englishlearning.enums.PremiumPackageType;
import com.manhhiepxyz.englishlearning.enums.TransactionStatus;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.payment.TransactionRepository;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import com.manhhiepxyz.englishlearning.service.payment.model.PaymentGatewayCallbackResult;
import com.manhhiepxyz.englishlearning.service.payment.model.PaymentGatewayInitiationResult;
import com.manhhiepxyz.englishlearning.service.payment.provider.PaymentProviderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class PaymentService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final PaymentGatewayProperties paymentGatewayProperties;
    private final Map<PaymentMethod, PaymentProviderService> providerServices;

    public PaymentService(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            PaymentGatewayProperties paymentGatewayProperties,
            List<PaymentProviderService> providerServices) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.paymentGatewayProperties = paymentGatewayProperties;
        this.providerServices = new EnumMap<>(PaymentMethod.class);
        providerServices.forEach(service -> this.providerServices.put(service.getPaymentMethod(), service));
    }

    public PaymentInitiationResponse initiatePayment(Long userId, CreateTransactionRequest request, String clientIp) {
        PricingSnapshot pricingSnapshot = resolvePricing(request);
        validateAmount(pricingSnapshot.amount());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .transactionCode(generateTransactionCode())
                .user(user)
                .amount(pricingSnapshot.amount())
                .status(TransactionStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .description("Premium account upgrade")
                .premiumDurationDays(pricingSnapshot.durationDays())
                .build());

        PaymentProviderService providerService = providerServices.get(request.getPaymentMethod());
        if (providerService == null) {
            throw new IllegalStateException("Unsupported payment method: " + request.getPaymentMethod());
        }

        PaymentGatewayInitiationResult gatewayResult = providerService.createPayment(transaction, clientIp);

        return PaymentInitiationResponse.builder()
                .transaction(mapToDto(transaction))
                .paymentMethod(request.getPaymentMethod())
                .paymentUrl(gatewayResult.getPaymentUrl())
                .deeplink(gatewayResult.getDeeplink())
                .qrCodeUrl(gatewayResult.getQrCodeUrl())
                .expiresAt(gatewayResult.getExpiresAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<PremiumPackageDto> getPremiumPackages() {
        List<PremiumPackageDto> packages = new ArrayList<>();
        for (Map.Entry<PremiumPackageType, PricingSnapshot> entry : getPackagePricingMap().entrySet()) {
            PremiumPackageType packageType = entry.getKey();
            PricingSnapshot pricing = entry.getValue();
            packages.add(PremiumPackageDto.builder()
                    .packageType(packageType)
                    .name(resolvePackageName(packageType))
                    .durationDays(pricing.durationDays())
                    .price(pricing.amount())
                    .discountPercent(resolveDiscountPercent(packageType))
                    .description(resolvePackageDescription(packageType))
                    .build());
        }

        packages.sort(Comparator.comparingInt(PremiumPackageDto::getDurationDays));
        return packages;
    }

    @Transactional(readOnly = true)
    public Transaction getUserTransaction(String transactionCode, Long userId) {
        return transactionRepository.findByTransactionCodeAndUserId(transactionCode, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionCode));
    }

    @Transactional(readOnly = true)
    public TransactionDto getUserTransactionDto(String transactionCode, Long userId) {
        return mapToDto(getUserTransaction(transactionCode, userId));
    }

    @Transactional(readOnly = true)
    public List<TransactionDto> getUserTransactions(Long userId) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public TransactionDto cancelUserTransaction(String transactionCode, Long userId) {
        Transaction transaction = getUserTransaction(transactionCode, userId);
        if (!TransactionStatus.PENDING.equals(transaction.getStatus())) {
            throw new IllegalStateException("Chi co the huy giao dich dang cho thanh toan");
        }
        markTransactionFailure(transaction, null, "USER_CANCELLED", "Nguoi dung huy giao dich");
        return mapToDto(transaction);
    }

    public Transaction processSuccessfulTransaction(String transactionCode, int premiumDurationDays) {
        Transaction transaction = transactionRepository.findByTransactionCodeWithUser(transactionCode)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionCode));

        if (transaction.getPremiumDurationDays() == null || transaction.getPremiumDurationDays() <= 0) {
            transaction.setPremiumDurationDays(premiumDurationDays);
        }

        return markTransactionSuccess(transaction, null, "MANUAL_SUCCESS", "Manual success update");
    }

    public Transaction processSuccessfulTransaction(String transactionCode) {
        Transaction transaction = transactionRepository.findByTransactionCodeWithUser(transactionCode)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionCode));
        return markTransactionSuccess(transaction, null, "SUCCESS", "Gateway success");
    }

    public Transaction processFailedTransaction(String transactionCode) {
        Transaction transaction = transactionRepository.findByTransactionCodeWithUser(transactionCode)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionCode));
        return markTransactionFailure(transaction, null, "MANUAL_FAILED", "Manual failure update");
    }

    @org.springframework.transaction.annotation.Transactional
    public Transaction processGatewayCallback(PaymentGatewayCallbackResult callbackResult) {
        log.info("Processing gateway callback for transaction: {}", callbackResult.getTransactionCode());

        Transaction transaction = transactionRepository.findByTransactionCodeWithUser(callbackResult.getTransactionCode())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found: " + callbackResult.getTransactionCode()));

        // If already success, just return it (idempotency)
        if (TransactionStatus.SUCCESS.equals(transaction.getStatus())) {
            log.info("Transaction {} already processed successfully, returning early.", transaction.getTransactionCode());
            return transaction;
        }

        // Verification: Amount check (using compareTo for BigDecimal)
        if (callbackResult.getAmount() != null && transaction.getAmount() != null) {
            if (transaction.getAmount().compareTo(callbackResult.getAmount()) != 0) {
                log.error("Transaction amount mismatch! DB: {}, Gateway: {}",
                        transaction.getAmount(), callbackResult.getAmount());
                return markTransactionFailure(transaction, callbackResult.getGatewayTransactionId(),
                        "99", "Amount mismatch");
            }
        }

        if (callbackResult.isSuccess()) {
            return markTransactionSuccess(
                    transaction,
                    callbackResult.getGatewayTransactionId(),
                    callbackResult.getResponseCode(),
                    callbackResult.getMessage());
        }

        return markTransactionFailure(
                transaction,
                callbackResult.getGatewayTransactionId(),
                callbackResult.getResponseCode(),
                callbackResult.getMessage());
    }

    public void checkAndDowngradePremium(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (AccountTier.PREMIUM.equals(user.getAccountTier()) && user.getPremiumExpireDate() != null
                && LocalDateTime.now().isAfter(user.getPremiumExpireDate())) {
            user.setAccountTier(AccountTier.FREE);
            user.setPremiumExpireDate(null);
            userRepository.save(user);
            log.info("User {} premium has expired, downgraded to FREE", userId);
        }
    }

    @Transactional(readOnly = true)
    public AccountTier getUserAccountTier(Long userId) {
        checkAndDowngradePremium(userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId))
                .getAccountTier();
    }

    private Transaction markTransactionSuccess(
            Transaction transaction,
            String gatewayTransactionId,
            String responseCode,
            String gatewayMessage) {
        if (TransactionStatus.SUCCESS.equals(transaction.getStatus())) {
            log.info("Transaction {} was already successful.", transaction.getTransactionCode());
            return transaction;
        }

        if (TransactionStatus.FAILED.equals(transaction.getStatus())) {
            throw new IllegalStateException("Transaction is already marked as FAILED");
        }

        if (transaction.getPremiumDurationDays() == null || transaction.getPremiumDurationDays() <= 0) {
            throw new IllegalArgumentException("premiumDurationDays must be greater than 0");
        }

        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setCompletedAt(LocalDateTime.now());
        updateGatewayMetadata(transaction, gatewayTransactionId, responseCode, gatewayMessage);
        transactionRepository.save(transaction);

        User user = transaction.getUser();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentExpiry = user.getPremiumExpireDate();
        LocalDateTime premiumStart = currentExpiry != null && currentExpiry.isAfter(now) ? currentExpiry : now;
        user.setAccountTier(AccountTier.PREMIUM);
        user.setPremiumExpireDate(premiumStart.plusDays(transaction.getPremiumDurationDays()));
        userRepository.save(user);

        log.info("Transaction {} processed successfully. User {} upgraded to PREMIUM",
                transaction.getTransactionCode(), user.getId());
        return transaction;
    }

    private Transaction markTransactionFailure(
            Transaction transaction,
            String gatewayTransactionId,
            String responseCode,
            String gatewayMessage) {
        if (TransactionStatus.FAILED.equals(transaction.getStatus())) {
            updateGatewayMetadata(transaction, gatewayTransactionId, responseCode, gatewayMessage);
            return transactionRepository.save(transaction);
        }

        if (TransactionStatus.SUCCESS.equals(transaction.getStatus())) {
            log.warn("Ignoring failure callback for already successful transaction {}", transaction.getTransactionCode());
            return transaction;
        }

        transaction.setStatus(TransactionStatus.FAILED);
        transaction.setCompletedAt(LocalDateTime.now());
        updateGatewayMetadata(transaction, gatewayTransactionId, responseCode, gatewayMessage);
        transactionRepository.save(transaction);

        log.warn("Transaction {} failed", transaction.getTransactionCode());
        return transaction;
    }

    private void updateGatewayMetadata(
            Transaction transaction,
            String gatewayTransactionId,
            String responseCode,
            String gatewayMessage) {
        if (gatewayTransactionId != null && !gatewayTransactionId.isBlank()) {
            transaction.setGatewayTransactionId(gatewayTransactionId);
        }
        transaction.setGatewayResponseCode(responseCode);
        transaction.setGatewayMessage(gatewayMessage);
    }

    private int resolvePremiumDurationDays(Integer premiumDurationDays) {
        int resolved = premiumDurationDays != null
                ? premiumDurationDays
                : paymentGatewayProperties.getDefaultPremiumDurationDays();
        if (resolved <= 0) {
            throw new IllegalArgumentException("premiumDurationDays must be greater than 0");
        }
        return resolved;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        if (amount.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Amount must be a whole VND value");
        }
    }

    private TransactionDto mapToDto(Transaction transaction) {
        return TransactionDto.builder()
                .id(transaction.getId())
                .transactionCode(transaction.getTransactionCode())
                .userId(transaction.getUser().getId())
                .username(transaction.getUser().getUsername())
                .email(transaction.getUser().getEmail())
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .paymentMethod(transaction.getPaymentMethod())
                .description(transaction.getDescription())
                .premiumDurationDays(transaction.getPremiumDurationDays())
                .createdAt(transaction.getCreatedAt())
                .completedAt(transaction.getCompletedAt())
                .build();
    }

    private PricingSnapshot resolvePricing(CreateTransactionRequest request) {
        if (request.getPackageType() != null) {
            PricingSnapshot packagePricing = getPackagePricingMap().get(request.getPackageType());
            if (packagePricing == null) {
                throw new IllegalArgumentException("Unsupported package type: " + request.getPackageType());
            }
            return packagePricing;
        }

        if (request.getAmount() == null) {
            throw new IllegalArgumentException("packageType or amount is required");
        }

        int premiumDurationDays = resolvePremiumDurationDays(request.getPremiumDurationDays());
        return new PricingSnapshot(request.getAmount(), premiumDurationDays);
    }

    private Map<PremiumPackageType, PricingSnapshot> getPackagePricingMap() {
        Map<PremiumPackageType, PricingSnapshot> pricing = new EnumMap<>(PremiumPackageType.class);
        pricing.put(PremiumPackageType.MONTH_1, new PricingSnapshot(new BigDecimal("99000"), 30));
        pricing.put(PremiumPackageType.MONTH_6, new PricingSnapshot(new BigDecimal("499000"), 180));
        pricing.put(PremiumPackageType.MONTH_12, new PricingSnapshot(new BigDecimal("899000"), 365));
        return pricing;
    }

    private String resolvePackageName(PremiumPackageType packageType) {
        return switch (packageType) {
            case MONTH_1  -> "Gói 1 tháng";
            case MONTH_6  -> "Gói 6 tháng";
            case MONTH_12 -> "Gói 12 tháng";
        };
    }

    private String resolvePackageDescription(PremiumPackageType packageType) {
        return switch (packageType) {
            case MONTH_1  -> "Phù hợp để trải nghiệm Premium";
            case MONTH_6  -> "Tiết kiệm hơn khi học dài hạn";
            case MONTH_12 -> "Gói tiết kiệm tối ưu cho mục tiêu lâu dài";
        };
    }

    private int resolveDiscountPercent(PremiumPackageType packageType) {
        return switch (packageType) {
            case MONTH_1 -> 0;
            case MONTH_6 -> 16;
            case MONTH_12 -> 24;
        };
    }

    private String generateTransactionCode() {
        return "TXN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private record PricingSnapshot(BigDecimal amount, int durationDays) {
    }
}
