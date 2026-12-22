package com.smartxerox.payment.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
@RestController
public class PaymentHealthController {
    @GetMapping("/api/v1/payments/health")
    public Map<String, String> health() { return Map.of("status", "UP", "service", "payment-service"); }
}
