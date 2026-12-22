package com.smartxerox.pricing.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PricingProfileResponse(UUID shopId, String currency, BigDecimal bwInkPerPage,
                                    BigDecimal colorInkPerPage, BigDecimal paperPerA4Sheet,
                                    BigDecimal a3Multiplier, BigDecimal taxPercent,
                                    Instant createdAt, Instant updatedAt) {}
