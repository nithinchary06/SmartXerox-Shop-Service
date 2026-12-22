package com.smartxerox.pricing.controller;

import com.smartxerox.pricing.dto.PricingProfileRequest;
import com.smartxerox.pricing.dto.PricingProfileResponse;
import com.smartxerox.pricing.dto.QuoteRequest;
import com.smartxerox.pricing.dto.QuoteResponse;
import com.smartxerox.pricing.service.PricingCalculator;
import com.smartxerox.pricing.service.PricingProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pricing")
public class PricingController {
    private final PricingCalculator calculator;
    private final PricingProfileService profiles;
    public PricingController(PricingCalculator calculator, PricingProfileService profiles) {
        this.calculator = calculator;
        this.profiles = profiles;
    }

    @PostMapping("/quote")
    public QuoteResponse quote(@Valid @RequestBody QuoteRequest request) { return calculator.calculate(request); }

    @GetMapping("/profiles/{shopId}")
    public PricingProfileResponse getProfile(@PathVariable UUID shopId) { return profiles.toResponse(profiles.getProfile(shopId)); }

    @PutMapping("/profiles/{shopId}")
    public PricingProfileResponse updateProfile(@PathVariable UUID shopId,
            @Valid @RequestBody PricingProfileRequest request) { return profiles.updateProfile(shopId, request); }
}
