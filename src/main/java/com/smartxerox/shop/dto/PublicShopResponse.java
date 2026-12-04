package com.smartxerox.shop.dto;

import com.smartxerox.shop.enums.ShopStatus;
import java.time.Instant;
import java.util.UUID;

/** Public shop profile. Owner contact details are intentionally excluded. */
public record PublicShopResponse(
        UUID id,
        String shopCode,
        String name,
        String address,
        ShopStatus status,
        Instant createdAt,
        Instant updatedAt) {
}
