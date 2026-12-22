package com.smartxerox.pricing.service;

import com.smartxerox.pricing.dto.QuoteRequest;
import com.smartxerox.pricing.dto.QuoteResponse;
import com.smartxerox.pricing.entity.PricingProfile;
import com.smartxerox.pricing.enums.PaperSize;
import com.smartxerox.pricing.enums.PrintSides;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PricingCalculator {
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final int MONEY_SCALE = 2;
    private final PricingProfileService profiles;

    public PricingCalculator(PricingProfileService profiles) { this.profiles = profiles; }

    public QuoteResponse calculate(QuoteRequest request) {
        int selectedPages = request.selectedPageCount() == null ? request.pageCount() : request.selectedPageCount();
        if (selectedPages < 1 || selectedPages > request.pageCount()) {
            throw new IllegalArgumentException("Selected page count must be between 1 and document page count");
        }
        PricingProfile profile = profiles.getProfile(request.shopId());
        int impressions = Math.multiplyExact(selectedPages, request.copies());
        int sheetsPerCopy = request.sides() == PrintSides.DUPLEX ? (selectedPages + 1) / 2 : selectedPages;
        int sheets = Math.multiplyExact(sheetsPerCopy, request.copies());
        BigDecimal sizeMultiplier = request.paperSize() == PaperSize.A3 ? profile.getA3Multiplier() : ONE;
        BigDecimal inkRate = request.color() ? profile.getColorInkPerPage() : profile.getBwInkPerPage();
        BigDecimal printingCharge = money(inkRate.multiply(BigDecimal.valueOf(impressions)).multiply(sizeMultiplier));
        BigDecimal paperCharge = money(profile.getPaperPerA4Sheet().multiply(BigDecimal.valueOf(sheets)).multiply(sizeMultiplier));
        BigDecimal subtotal = money(printingCharge.add(paperCharge));
        BigDecimal tax = money(subtotal.multiply(profile.getTaxPercent()).divide(HUNDRED, 6, RoundingMode.HALF_UP));
        BigDecimal total = money(subtotal.add(tax));
        return new QuoteResponse(request.shopId(), profile.getCurrency(), request.pageCount(), selectedPages,
                request.copies(), impressions, sheets, request.color(), request.paperSize(), request.sides(),
                printingCharge, paperCharge, subtotal, profile.getTaxPercent(), tax, total);
    }

    private BigDecimal money(BigDecimal value) { return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP); }
}
