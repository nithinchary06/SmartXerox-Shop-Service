package com.smartxerox.shop.dto;
import com.smartxerox.shop.enums.ShopStatus;
import java.util.UUID;
public record AvailabilityResponse(UUID shopId,String shopCode,ShopStatus status,boolean acceptingOrders) {}