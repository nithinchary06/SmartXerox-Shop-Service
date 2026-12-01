package com.smartxerox.shop.service;

import com.smartxerox.shop.dto.RegisterShopRequest;
import com.smartxerox.shop.dto.AvailabilityResponse;
import com.smartxerox.shop.dto.ShopResponse;
import com.smartxerox.shop.entity.Shop;
import com.smartxerox.shop.enums.ShopStatus;
import com.smartxerox.shop.exception.ShopNotFoundException;
import com.smartxerox.shop.repository.ShopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShopServiceTest {
    @Mock ShopRepository repository;
    ShopService service;

    @BeforeEach
    void setUp() {
        service = new ShopService(repository, "https://smartxerox.example/shop/");
    }

    @Test
    void registrationCreatesClosedShopAndCode() {
        when(repository.existsByShopCode(anyString())).thenReturn(false);
        when(repository.save(any(Shop.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ShopResponse response = service.register(new RegisterShopRequest(
                "  Sai Xerox  ", "  Owner Name  ", "+919876543210", " Hyderabad "));

        ArgumentCaptor<Shop> captor = ArgumentCaptor.forClass(Shop.class);
        verify(repository).save(captor.capture());
        Shop saved = captor.getValue();
        assertEquals("Sai Xerox", saved.getName());
        assertEquals("Owner Name", saved.getOwnerName());
        assertEquals("Hyderabad", saved.getAddress());
        assertEquals(ShopStatus.CLOSED, saved.getStatus());
        assertTrue(saved.getShopCode().matches("SX-[A-F0-9]{10}"));
        assertEquals(saved.getShopCode(), response.shopCode());
        assertEquals(ShopStatus.CLOSED, response.status());
    }

    @Test
    void availabilityIsTrueOnlyWhenOpen() {
        Shop shop = shop(ShopStatus.TEMPORARILY_UNAVAILABLE);
        when(repository.findById(shop.getId())).thenReturn(Optional.of(shop));

        AvailabilityResponse result = service.availability(shop.getId());

        assertEquals(ShopStatus.TEMPORARILY_UNAVAILABLE, result.status());
        assertFalse(result.acceptingOrders());
    }

    @Test
    void openShopAcceptsOrders() {
        Shop shop = shop(ShopStatus.OPEN);
        when(repository.findById(shop.getId())).thenReturn(Optional.of(shop));

        assertTrue(service.availability(shop.getId()).acceptingOrders());
    }

    @Test
    void updateStatusPersistsNewStatus() {
        Shop shop = shop(ShopStatus.CLOSED);
        when(repository.findById(shop.getId())).thenReturn(Optional.of(shop));
        when(repository.save(shop)).thenReturn(shop);

        ShopResponse result = service.updateStatus(shop.getId(), ShopStatus.OPEN);

        assertEquals(ShopStatus.OPEN, result.status());
        assertEquals(ShopStatus.OPEN, shop.getStatus());
        verify(repository).save(shop);
    }

    @Test
    void unknownShopThrowsNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ShopNotFoundException.class, () -> service.getById(id));
    }

    @Test
    void shopCodeLookupIsCaseInsensitive() {
        Shop shop = shop(ShopStatus.CLOSED);
        shop.setShopCode("SX-ABCDEF1234");
        when(repository.findByShopCode("SX-ABCDEF1234")).thenReturn(Optional.of(shop));

        assertEquals(shop.getShopCode(), service.getByCode("sx-abcdef1234").shopCode());
    }

    @Test
    void qrPayloadUsesConfiguredBaseUrlAndCode() {
        Shop shop = shop(ShopStatus.CLOSED);
        shop.setShopCode("SX-ABCDEF1234");
        when(repository.findById(shop.getId())).thenReturn(Optional.of(shop));

        assertEquals("https://smartxerox.example/shop/SX-ABCDEF1234", service.qrPayload(shop.getId()));
    }

    private Shop shop(ShopStatus status) {
        Shop shop = new Shop();
        shop.setShopCode("SX-TEST123456");
        shop.setName("Test Xerox");
        shop.setOwnerName("Test Owner");
        shop.setPhone("+919876543210");
        shop.setAddress("Test Address");
        shop.setStatus(status);
        // UUID is assigned by JPA; these service tests need a stable ID without persisting.
        return shopWithId(shop);
    }

    private Shop shopWithId(Shop source) {
        try {
            var field = Shop.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(source, UUID.randomUUID());
            return source;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
