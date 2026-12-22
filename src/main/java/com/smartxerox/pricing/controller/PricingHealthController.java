package com.smartxerox.pricing.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class PricingHealthController {
    @GetMapping("/api/v1/pricing/health")
    public Map<String, String> health() { return Map.of("status", "UP", "service", "pricing-service"); }
}
