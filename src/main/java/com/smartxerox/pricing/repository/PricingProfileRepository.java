package com.smartxerox.pricing.repository;

import com.smartxerox.pricing.entity.PricingProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PricingProfileRepository extends JpaRepository<PricingProfile, UUID> {}
