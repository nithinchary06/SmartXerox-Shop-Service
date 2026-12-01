package com.smartxerox.shop.dto;
import com.smartxerox.shop.enums.ShopStatus;
import java.time.Instant;
import java.util.UUID;
public record ShopResponse(UUID id,String shopCode,String name,String ownerName,String phone,String address,ShopStatus status,Instant createdAt,Instant updatedAt) {}