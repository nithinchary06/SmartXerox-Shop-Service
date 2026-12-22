package com.smartxerox.order.client;

import com.smartxerox.order.dto.ShopAvailability;
import com.smartxerox.shop.service.ShopService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ShopClient {
    private final ShopService shops;
    public ShopClient(ShopService shops) { this.shops = shops; }
    public ShopAvailability getAvailability(UUID shopId) {
        try {
            var a = shops.availability(shopId);
            return new ShopAvailability(a.shopId(), a.shopCode(), a.status().name(), a.acceptingOrders());
        } catch (RuntimeException e) {
            throw new ExternalServiceException("Shop module lookup failed", e);
        }
    }
}
