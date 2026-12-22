package com.smartxerox.pricing.dto;

import com.smartxerox.pricing.enums.PaperSize;
import com.smartxerox.pricing.enums.PrintSides;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record QuoteRequest(
        @NotNull UUID shopId,
        @Min(1) @Max(500) int pageCount,
        @Min(1) @Max(1000) int copies,
        @Min(1) Integer selectedPageCount,
        @NotNull PaperSize paperSize,
        @NotNull PrintSides sides,
        boolean color
) {}
