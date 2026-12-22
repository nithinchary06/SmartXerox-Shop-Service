package com.smartxerox.pricing.dto;

import com.smartxerox.pricing.enums.PaperSize;
import com.smartxerox.pricing.enums.PrintSides;
import java.math.BigDecimal;
import java.util.UUID;

public record QuoteResponse(UUID shopId, String currency, int documentPageCount,
                           int selectedPageCount, int copies, int impressions, int sheets,
                           boolean color, PaperSize paperSize, PrintSides sides,
                           BigDecimal printingCharge, BigDecimal paperCharge,
                           BigDecimal subtotal, BigDecimal taxPercent, BigDecimal taxAmount,
                           BigDecimal total) {}
