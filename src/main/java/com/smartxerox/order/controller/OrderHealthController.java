package com.smartxerox.order.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class OrderHealthController {
    @GetMapping("/api/v1/orders/health")
    public Map<String, String> health() { return Map.of("status", "UP", "service", "order-service"); }
}
