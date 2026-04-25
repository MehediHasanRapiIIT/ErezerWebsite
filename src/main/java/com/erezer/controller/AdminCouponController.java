package com.erezer.controller;

import com.erezer.dto.request.CreateCouponRequest;
import com.erezer.dto.response.ApiResponse;
import com.erezer.dto.response.CouponResponse;
import com.erezer.dto.response.CouponUsageResponse;
import com.erezer.security.SecurityUtils;
import com.erezer.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/coupons")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminCouponController {

    private final CouponService couponService;
    private final SecurityUtils securityUtils;

    public AdminCouponController(CouponService couponService, SecurityUtils securityUtils) {
        this.couponService = couponService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CouponResponse>>> getAllCoupons() {
        return ResponseEntity.ok(ApiResponse.success(couponService.getAllCoupons()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CouponResponse>> createCoupon(
            @Valid @RequestBody CreateCouponRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(couponService.createCoupon(request, userId), "Coupon created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CouponResponse>> updateCoupon(
            @PathVariable UUID id,
            @Valid @RequestBody CreateCouponRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                couponService.updateCoupon(id, request), "Coupon updated"));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<CouponResponse>> toggleCoupon(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                couponService.toggleCoupon(id), "Coupon toggled"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(@PathVariable UUID id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Coupon deleted"));
    }

    @GetMapping("/{id}/usages")
    public ResponseEntity<ApiResponse<List<CouponUsageResponse>>> getCouponUsages(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(couponService.getCouponUsages(id)));
    }
}
