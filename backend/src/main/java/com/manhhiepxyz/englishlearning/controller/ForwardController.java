package com.manhhiepxyz.englishlearning.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Map;

/**
 * Controller to handle SPA routing.
 * Forwards all non-API and non-static resource paths to index.html 
 * so that Vue Router can handle the routing on the client side.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ForwardController {

    @org.springframework.beans.factory.annotation.Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    private final com.manhhiepxyz.englishlearning.service.payment.provider.VnpayGatewayService vnpayGatewayService;
    private final com.manhhiepxyz.englishlearning.service.payment.PaymentService paymentService;

    @RequestMapping(value = "/payment-result")
    public String redirectPaymentResult(jakarta.servlet.http.HttpServletRequest request) {
        // Fallback: Process payment result directly from redirect if IPN is missed
        try {
            java.util.Map<String, String> params = new java.util.HashMap<>();
            request.getParameterMap().forEach((key, values) -> {
                if (values != null && values.length > 0) {
                    params.put(key, values[0]);
                }
            });

            if (params.containsKey("vnp_SecureHash")) {
                com.manhhiepxyz.englishlearning.service.payment.model.PaymentGatewayCallbackResult callback = vnpayGatewayService.verifyCallback(params);
                paymentService.processGatewayCallback(callback);
            }
        } catch (Exception e) {
            // Log error but continue to redirect so user sees the result page
            log.error("Error processing payment fallback in redirect: {}", e.getMessage());
        }

        String queryString = request.getQueryString();
        String target = frontendUrl + "/user/payment-result" + (queryString != null ? "?" + queryString : "");
        return "redirect:" + target;
    }

    @RequestMapping(value = "{path:[^\\.]*}")
    public String redirect() {
        return "redirect:" + frontendUrl;
    }
}
