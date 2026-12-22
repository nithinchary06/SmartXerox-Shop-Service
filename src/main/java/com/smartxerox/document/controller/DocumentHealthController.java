package com.smartxerox.document.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class DocumentHealthController {
    @GetMapping("/api/v1/documents/health")
    public Map<String, String> health() { return Map.of("status", "UP", "service", "document-service"); }
}
