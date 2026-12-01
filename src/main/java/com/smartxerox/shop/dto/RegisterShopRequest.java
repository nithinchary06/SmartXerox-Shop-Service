package com.smartxerox.shop.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record RegisterShopRequest(
 @NotBlank @Size(min=2,max=120) String name,
 @NotBlank @Size(min=2,max=120) String ownerName,
 @NotBlank @Pattern(regexp="^[+]?[0-9\\s()\\-]{7,20}$", message="Phone number format is invalid") String phone,
 @NotBlank @Size(min=5,max=500) String address
) {}