package com.erezer.controller;

import com.erezer.dto.request.ApplyCouponRequest;
import com.erezer.dto.response.ApiResponse;
import com.erezer.dto.response.CouponValidationResult;
import com.erezer.security.SecurityUtils;
import com.erezer.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/cart/coupon")
public class CouponController {

    private final CouponService couponService;
    private final SecurityUtils securityUtils;

    public CouponController(CouponService couponService, SecurityUtils securityUtils) {
        this.couponService = couponService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CouponValidationResult>> applyCoupon(
            @Valid @RequestBody ApplyCouponRequest request,
            @RequestParam(defaultValue = "0") BigDecimal cartTotal) {
        var userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(
                couponService.validateAndApply(request.code(), userId, cartTotal),
                "Coupon applied"));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> removeCoupon() {
        // Coupon removal is handled client-side (no server state for cart yet)
        return ResponseEntity.ok(ApiResponse.success(null, "Coupon removed"));
    }
}
