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
 private final ShopRepository repository; private final String publicShopBaseUrl;
 public ShopService(ShopRepository repository,@Value("${smartxerox.public-shop-base-url:http://localhost:3000/shop}") String baseUrl){this.repository=repository;this.publicShopBaseUrl=baseUrl.replaceAll("/+$","");}
 public ShopResponse register(RegisterShopRequest request){
  Shop shop=new Shop();shop.setName(request.name().trim());shop.setOwnerName(request.ownerName().trim());shop.setPhone(request.phone().trim());shop.setAddress(request.address().trim());shop.setStatus(ShopStatus.CLOSED);shop.setShopCode(newUniqueCode());return toResponse(repository.save(shop));
 }
 @Transactional(readOnly=true) public ShopResponse getById(UUID id){return toResponse(repository.findById(id).orElseThrow(()->new ShopNotFoundException("Shop not found: "+id)));}
 @Transactional(readOnly=true) public ShopResponse getByCode(String code){return toResponse(repository.findByShopCode(code.toUpperCase()).orElseThrow(()->new ShopNotFoundException("Shop not found for code: "+code)));}
 public ShopResponse updateStatus(UUID id,ShopStatus status){Shop shop=repository.findById(id).orElseThrow(()->new ShopNotFoundException("Shop not found: "+id));shop.setStatus(status);return toResponse(repository.save(shop));}
 @Transactional(readOnly=true) public AvailabilityResponse availability(UUID id){Shop s=repository.findById(id).orElseThrow(()->new ShopNotFoundException("Shop not found: "+id));return new AvailabilityResponse(s.getId(),s.getShopCode(),s.getStatus(),s.getStatus()==ShopStatus.OPEN);}
 @Transactional(readOnly=true) public String qrPayload(UUID id){Shop s=repository.findById(id).orElseThrow(()->new ShopNotFoundException("Shop not found: "+id));return publicShopBaseUrl+"/"+s.getShopCode();}
 private String newUniqueCode(){String code;do{code="SX-"+UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase();}while(repository.existsByShopCode(code));return code;}
 private ShopResponse toResponse(Shop s){return new ShopResponse(s.getId(),s.getShopCode(),s.getName(),s.getOwnerName(),s.getPhone(),s.getAddress(),s.getStatus(),s.getCreatedAt(),s.getUpdatedAt());}
}