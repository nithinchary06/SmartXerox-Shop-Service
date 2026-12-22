package com.smartxerox.printer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
@RestController
public class PrinterHealthController {
    @GetMapping("/api/v1/printers/health") public Map<String, String> health() { return Map.of("status", "UP", "service", "printer-service"); }
}
