package com.erezer.repository;

import com.erezer.entity.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsage, UUID> {
    long countByCouponIdAndUserId(UUID couponId, UUID userId);

    long countByCouponId(UUID couponId);

    List<CouponUsage> findAllByCouponId(UUID couponId);
}
