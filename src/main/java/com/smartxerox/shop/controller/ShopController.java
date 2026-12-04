package com.smartxerox.shop.controller;

import com.smartxerox.shop.dto.*;
import com.smartxerox.shop.service.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shops")
public class ShopController {
    private final ShopService service;
    private final QrCodeService qr;

    public ShopController(ShopService service, QrCodeService qr) {
        this.service = service;
        this.qr = qr;
    }

    @PostMapping
    public ResponseEntity<ShopResponse> register(@Valid @RequestBody RegisterShopRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    @GetMapping("/{id}")
    public PublicShopResponse get(@PathVariable UUID id) {
        return service.getById(id);
    }

    @GetMapping("/code/{shopCode}")
    public PublicShopResponse getCode(@PathVariable String shopCode) {
        return service.getByCode(shopCode);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse availability(@PathVariable UUID id) {
        return service.availability(id);
    }

    @PatchMapping("/{id}/status")
    public ShopResponse status(@PathVariable UUID id, @Valid @RequestBody UpdateShopStatusRequest request) {
        return service.updateStatus(id, request.status());
    }

    @GetMapping(value = "/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrImage(@PathVariable UUID id) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noCache()).body(qr.png(service.qrPayload(id), 320));
    }
}
