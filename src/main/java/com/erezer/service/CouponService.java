package com.erezer.service;

import com.erezer.dto.request.CreateCouponRequest;
import com.erezer.dto.response.CouponResponse;
import com.erezer.dto.response.CouponUsageResponse;
import com.erezer.dto.response.CouponValidationResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CouponService {
    CouponValidationResult validateAndApply(String code, UUID userId, BigDecimal cartTotal);

    List<CouponResponse> getAllCoupons();

    CouponResponse getById(UUID id);

    CouponResponse createCoupon(CreateCouponRequest request, UUID createdBy);

    CouponResponse updateCoupon(UUID id, CreateCouponRequest request);

    CouponResponse toggleCoupon(UUID id);

    void deleteCoupon(UUID id);

    List<CouponUsageResponse> getCouponUsages(UUID couponId);
}
