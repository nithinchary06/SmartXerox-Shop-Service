package com.smartxerox.shop.service;

import com.smartxerox.shop.dto.*;
import com.smartxerox.shop.entity.Shop;
import com.smartxerox.shop.enums.ShopStatus;
import com.smartxerox.shop.exception.ShopNotFoundException;
import com.smartxerox.shop.repository.ShopRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ShopService {
    private final ShopRepository repository;
    private final String publicShopBaseUrl;

    public ShopService(ShopRepository repository,
            @Value("${smartxerox.public-shop-base-url:http://localhost:3000/shop}") String baseUrl) {
        this.repository = repository;
        this.publicShopBaseUrl = baseUrl.replaceAll("/+$", "");
    }

    public ShopResponse register(RegisterShopRequest request) {
        Shop shop = new Shop();
        shop.setName(request.name().trim());
        shop.setOwnerName(request.ownerName().trim());
        shop.setPhone(request.phone().trim());
        shop.setAddress(request.address().trim());
        shop.setStatus(ShopStatus.CLOSED);
        shop.setShopCode(newUniqueCode());
        return toAdminResponse(repository.save(shop));
    }

    @Transactional(readOnly = true)
    public PublicShopResponse getById(UUID id) {
        return toPublicResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public PublicShopResponse getByCode(String code) {
        Shop shop = repository.findByShopCode(code.toUpperCase())
                .orElseThrow(() -> new ShopNotFoundException("Shop not found for code: " + code));
        return toPublicResponse(shop);
    }

    public ShopResponse updateStatus(UUID id, ShopStatus status) {
        Shop shop = findById(id);
        shop.setStatus(status);
        return toAdminResponse(repository.save(shop));
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse availability(UUID id) {
        Shop shop = findById(id);
        return new AvailabilityResponse(shop.getId(), shop.getShopCode(), shop.getStatus(),
                shop.getStatus() == ShopStatus.OPEN);
    }

    @Transactional(readOnly = true)
    public String qrPayload(UUID id) {
        Shop shop = findById(id);
        return publicShopBaseUrl + "/" + shop.getShopCode();
    }

    private Shop findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ShopNotFoundException("Shop not found: " + id));
    }

    private String newUniqueCode() {
        String code;
        do {
            code = "SX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        } while (repository.existsByShopCode(code));
        return code;
    }

    private ShopResponse toAdminResponse(Shop shop) {
        return new ShopResponse(shop.getId(), shop.getShopCode(), shop.getName(), shop.getOwnerName(),
                shop.getPhone(), shop.getAddress(), shop.getStatus(), shop.getCreatedAt(), shop.getUpdatedAt());
    }

    private PublicShopResponse toPublicResponse(Shop shop) {
        return new PublicShopResponse(shop.getId(), shop.getShopCode(), shop.getName(),
                shop.getAddress(), shop.getStatus(), shop.getCreatedAt(), shop.getUpdatedAt());
    }
}
