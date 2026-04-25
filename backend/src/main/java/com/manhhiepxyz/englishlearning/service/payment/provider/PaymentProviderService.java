package com.manhhiepxyz.englishlearning.service.payment.provider;

import com.manhhiepxyz.englishlearning.entity.payment.Transaction;
import com.manhhiepxyz.englishlearning.enums.PaymentMethod;
import com.manhhiepxyz.englishlearning.service.payment.model.PaymentGatewayInitiationResult;

public interface PaymentProviderService {
    PaymentMethod getPaymentMethod();

    PaymentGatewayInitiationResult createPayment(Transaction transaction, String clientIp);
}
