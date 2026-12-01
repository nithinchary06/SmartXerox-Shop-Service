package com.smartxerox.shop.entity;
import com.smartxerox.shop.enums.ShopStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(name="shops", uniqueConstraints=@UniqueConstraint(name="uk_shops_shop_code", columnNames="shop_code"))
public class Shop {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(name="shop_code", nullable=false, unique=true, length=16) private String shopCode;
 @Column(nullable=false, length=120) private String name;
 @Column(name="owner_name", nullable=false, length=120) private String ownerName;
 @Column(nullable=false, length=20) private String phone;
 @Column(nullable=false, length=500) private String address;
 @Enumerated(EnumType.STRING) @Column(nullable=false, length=32) private ShopStatus status=ShopStatus.CLOSED;
 @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
 @Column(name="updated_at", nullable=false) private Instant updatedAt;
 @PrePersist void createDates(){Instant now=Instant.now();createdAt=now;updatedAt=now;if(status==null)status=ShopStatus.CLOSED;}
 @PreUpdate void updateDate(){updatedAt=Instant.now();}
 public UUID getId(){return id;} public String getShopCode(){return shopCode;} public void setShopCode(String v){shopCode=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getOwnerName(){return ownerName;} public void setOwnerName(String v){ownerName=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public ShopStatus getStatus(){return status;} public void setStatus(ShopStatus v){status=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}