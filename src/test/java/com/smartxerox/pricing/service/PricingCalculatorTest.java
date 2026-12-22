package com.smartxerox.pricing.service;

import com.smartxerox.pricing.dto.QuoteRequest;
import com.smartxerox.pricing.dto.QuoteResponse;
import com.smartxerox.pricing.entity.PricingProfile;
import com.smartxerox.pricing.enums.PaperSize;
import com.smartxerox.pricing.enums.PrintSides;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricingCalculatorTest {
    PricingProfileService profiles;
    PricingCalculator calculator;
    PricingProfile profile;
    UUID shopId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        profiles = Mockito.mock(PricingProfileService.class);
        calculator = new PricingCalculator(profiles);
        profile = new PricingProfile();
        profile.setShopId(shopId);
        profile.setCurrency("INR");
        profile.setBwInkPerPage(new BigDecimal("0.50"));
        profile.setColorInkPerPage(new BigDecimal("3.00"));
        profile.setPaperPerA4Sheet(new BigDecimal("0.50"));
        profile.setA3Multiplier(new BigDecimal("2.00"));
        profile.setTaxPercent(BigDecimal.ZERO);
        when(profiles.getProfile(shopId)).thenReturn(profile);
    }

    @Test
    void calculatesSimplexBlackAndWhiteQuote() {
        QuoteResponse q = calculator.calculate(request(10, 2, null, PaperSize.A4, PrintSides.SIMPLEX, false));
        assertEquals(20, q.impressions());
        assertEquals(20, q.sheets());
        assertEquals(new BigDecimal("10.00"), q.printingCharge());
        assertEquals(new BigDecimal("10.00"), q.paperCharge());
        assertEquals(new BigDecimal("20.00"), q.total());
    }

    @Test
    void duplexReducesPaperSheetsButNotPageImpressions() {
        QuoteResponse q = calculator.calculate(request(10, 2, null, PaperSize.A4, PrintSides.DUPLEX, false));
        assertEquals(20, q.impressions());
        assertEquals(10, q.sheets());
        assertEquals(new BigDecimal("10.00"), q.printingCharge());
        assertEquals(new BigDecimal("5.00"), q.paperCharge());
        assertEquals(new BigDecimal("15.00"), q.total());
    }

    @Test
    void oddPageDuplexUsesCeilingForSheets() {
        QuoteResponse q = calculator.calculate(request(5, 2, null, PaperSize.A4, PrintSides.DUPLEX, false));
        assertEquals(10, q.impressions());
        assertEquals(6, q.sheets());
        assertEquals(new BigDecimal("5.00"), q.printingCharge());
        assertEquals(new BigDecimal("3.00"), q.paperCharge());
    }

    @Test
    void colorAndA3MultipliersAreApplied() {
        QuoteResponse q = calculator.calculate(request(3, 1, null, PaperSize.A3, PrintSides.DUPLEX, true));
        assertEquals(new BigDecimal("18.00"), q.printingCharge());
        assertEquals(new BigDecimal("2.00"), q.paperCharge());
        assertEquals(new BigDecimal("20.00"), q.total());
    }

    @Test
    void taxIsRoundedToTwoDecimalPlaces() {
        profile.setTaxPercent(new BigDecimal("18.00"));
        QuoteResponse q = calculator.calculate(request(2, 1, null, PaperSize.A4, PrintSides.SIMPLEX, false));
        assertEquals(new BigDecimal("2.00"), q.subtotal());
        assertEquals(new BigDecimal("0.36"), q.taxAmount());
        assertEquals(new BigDecimal("2.36"), q.total());
    }

    @Test
    void selectedPageCountCanReduceDocumentPages() {
        QuoteResponse q = calculator.calculate(request(10, 1, 4, PaperSize.A4, PrintSides.SIMPLEX, false));
        assertEquals(10, q.documentPageCount());
        assertEquals(4, q.selectedPageCount());
        assertEquals(4, q.impressions());
        assertEquals(new BigDecimal("4.00"), q.total());
    }

    @Test
    void selectedPagesCannotExceedDocumentPages() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(request(5, 1, 6, PaperSize.A4, PrintSides.SIMPLEX, false)));
    }

    private QuoteRequest request(int pages, int copies, Integer selected, PaperSize size, PrintSides sides, boolean color) {
        return new QuoteRequest(shopId, pages, copies, selected, size, sides, color);
    }
}
