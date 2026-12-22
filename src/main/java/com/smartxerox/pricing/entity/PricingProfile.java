package com.smartxerox.pricing.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pricing_profiles")
public class PricingProfile {
    @Id
    @Column(name = "shop_id", nullable = false)
    private UUID shopId;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Column(name = "bw_ink_per_page", nullable = false, precision = 10, scale = 2)
    private BigDecimal bwInkPerPage = new BigDecimal("0.50");

    @Column(name = "color_ink_per_page", nullable = false, precision = 10, scale = 2)
    private BigDecimal colorInkPerPage = new BigDecimal("3.00");

    @Column(name = "paper_per_a4_sheet", nullable = false, precision = 10, scale = 2)
    private BigDecimal paperPerA4Sheet = new BigDecimal("0.50");

    @Column(name = "a3_multiplier", nullable = false, precision = 6, scale = 3)
    private BigDecimal a3Multiplier = new BigDecimal("2.00");

    @Column(name = "tax_percent", nullable = false, precision = 6, scale = 3)
    private BigDecimal taxPercent = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void createDates() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate
    void updateDate() { updatedAt = Instant.now(); }

    public UUID getShopId() { return shopId; }
    public void setShopId(UUID shopId) { this.shopId = shopId; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getBwInkPerPage() { return bwInkPerPage; }
    public void setBwInkPerPage(BigDecimal bwInkPerPage) { this.bwInkPerPage = bwInkPerPage; }
    public BigDecimal getColorInkPerPage() { return colorInkPerPage; }
    public void setColorInkPerPage(BigDecimal colorInkPerPage) { this.colorInkPerPage = colorInkPerPage; }
    public BigDecimal getPaperPerA4Sheet() { return paperPerA4Sheet; }
    public void setPaperPerA4Sheet(BigDecimal paperPerA4Sheet) { this.paperPerA4Sheet = paperPerA4Sheet; }
    public BigDecimal getA3Multiplier() { return a3Multiplier; }
    public void setA3Multiplier(BigDecimal a3Multiplier) { this.a3Multiplier = a3Multiplier; }
    public BigDecimal getTaxPercent() { return taxPercent; }
    public void setTaxPercent(BigDecimal taxPercent) { this.taxPercent = taxPercent; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
