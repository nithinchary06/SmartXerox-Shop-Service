package com.smartxerox.shop.dto;
import com.smartxerox.shop.enums.ShopStatus;
import jakarta.validation.constraints.NotNull;
public record UpdateShopStatusRequest(@NotNull ShopStatus status) {}