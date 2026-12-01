package com.smartxerox.shop.repository;
import com.smartxerox.shop.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface ShopRepository extends JpaRepository<Shop,UUID> {
 Optional<Shop> findByShopCode(String shopCode);
 boolean existsByShopCode(String shopCode);
}