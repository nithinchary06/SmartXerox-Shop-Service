package com.smartxerox.order.client;

import com.smartxerox.order.dto.PricingQuoteRequest;
import com.smartxerox.order.dto.PricingQuoteResponse;
import com.smartxerox.pricing.dto.QuoteRequest;
import com.smartxerox.pricing.service.PricingCalculator;
import org.springframework.stereotype.Component;

@Component
public class PricingClient {
    private final PricingCalculator calculator;
    public PricingClient(PricingCalculator calculator) { this.calculator = calculator; }
    public PricingQuoteResponse quote(PricingQuoteRequest request) {
        try {
            var q = calculator.calculate(new QuoteRequest(request.shopId(), request.pageCount(),
                    request.copies(), request.selectedPageCount(),
                    com.smartxerox.pricing.enums.PaperSize.valueOf(request.paperSize().name()),
                    com.smartxerox.pricing.enums.PrintSides.valueOf(request.sides().name()), request.color()));
            return new PricingQuoteResponse(q.shopId(), q.currency(), q.documentPageCount(),
                    q.selectedPageCount(), q.copies(), q.impressions(), q.sheets(), q.color(),
                    com.smartxerox.order.enums.PaperSize.valueOf(q.paperSize().name()),
                    com.smartxerox.order.enums.PrintSides.valueOf(q.sides().name()),
                    q.printingCharge(), q.paperCharge(), q.subtotal(), q.taxPercent(), q.taxAmount(), q.total());
        } catch (RuntimeException e) {
            throw new ExternalServiceException("Pricing module calculation failed", e);
        }
    }
}
