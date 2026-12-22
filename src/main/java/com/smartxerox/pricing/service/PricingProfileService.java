package com.smartxerox.pricing.service;

import com.smartxerox.pricing.dto.PricingProfileRequest;
import com.smartxerox.pricing.dto.PricingProfileResponse;
import com.smartxerox.pricing.entity.PricingProfile;
import com.smartxerox.pricing.repository.PricingProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class PricingProfileService {
    private final PricingProfileRepository repository;
    public PricingProfileService(PricingProfileRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public PricingProfile getProfile(UUID shopId) {
        return repository.findById(shopId).orElseGet(() -> defaultProfile(shopId));
    }

    public PricingProfileResponse updateProfile(UUID shopId, PricingProfileRequest request) {
        PricingProfile profile = repository.findById(shopId).orElseGet(() -> defaultProfile(shopId));
        profile.setCurrency(request.currency());
        profile.setBwInkPerPage(request.bwInkPerPage());
        profile.setColorInkPerPage(request.colorInkPerPage());
        profile.setPaperPerA4Sheet(request.paperPerA4Sheet());
        profile.setA3Multiplier(request.a3Multiplier());
        profile.setTaxPercent(request.taxPercent());
        return toResponse(repository.save(profile));
    }

    public PricingProfile defaultProfile(UUID shopId) {
        PricingProfile profile = new PricingProfile();
        profile.setShopId(shopId);
        profile.setCurrency("INR");
        profile.setBwInkPerPage(new BigDecimal("0.50"));
        profile.setColorInkPerPage(new BigDecimal("3.00"));
        profile.setPaperPerA4Sheet(new BigDecimal("0.50"));
        profile.setA3Multiplier(new BigDecimal("2.00"));
        profile.setTaxPercent(BigDecimal.ZERO);
        return profile;
    }

    public PricingProfileResponse toResponse(PricingProfile p) {
        return new PricingProfileResponse(p.getShopId(), p.getCurrency(), p.getBwInkPerPage(),
                p.getColorInkPerPage(), p.getPaperPerA4Sheet(), p.getA3Multiplier(), p.getTaxPercent(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
