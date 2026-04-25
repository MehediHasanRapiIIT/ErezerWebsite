package com.erezer.controller;

import com.erezer.dto.request.CreateDiscountRequest;
import com.erezer.dto.response.ApiResponse;
import com.erezer.dto.response.DiscountResponse;
import com.erezer.dto.response.ProductResponse;
import com.erezer.security.SecurityUtils;
import com.erezer.service.DiscountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/discounts")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminDiscountController {

    private final DiscountService discountService;
    private final SecurityUtils securityUtils;

    public AdminDiscountController(DiscountService discountService, SecurityUtils securityUtils) {
        this.discountService = discountService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DiscountResponse>>> getAllDiscounts() {
        return ResponseEntity.ok(ApiResponse.success(discountService.getAllDiscounts()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<DiscountResponse>>> getActiveDiscounts() {
        return ResponseEntity.ok(ApiResponse.success(discountService.getActiveDiscounts()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscountResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(discountService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DiscountResponse>> createDiscount(
            @Valid @RequestBody CreateDiscountRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(discountService.createDiscount(request, userId), "Discount created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DiscountResponse>> updateDiscount(
            @PathVariable UUID id,
            @Valid @RequestBody CreateDiscountRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                discountService.updateDiscount(id, request), "Discount updated"));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<DiscountResponse>> toggleDiscount(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                discountService.toggleDiscount(id), "Discount toggled"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDiscount(@PathVariable UUID id) {
        discountService.deleteDiscount(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Discount deleted"));
    }

    @PatchMapping("/global")
    public ResponseEntity<ApiResponse<DiscountResponse>> setGlobalDiscount(
            @Valid @RequestBody CreateDiscountRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(
                discountService.setGlobalDiscount(request, userId), "Global discount set"));
    }

    @PatchMapping("/category/{catId}")
    public ResponseEntity<ApiResponse<DiscountResponse>> setCategoryDiscount(
            @PathVariable UUID catId,
            @Valid @RequestBody CreateDiscountRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(
                discountService.setCategoryDiscount(catId, request, userId), "Category discount set"));
    }

    @PatchMapping("/products/{productId}/discount")
    public ResponseEntity<ApiResponse<DiscountResponse>> setProductDiscount(
            @PathVariable UUID productId,
            @Valid @RequestBody CreateDiscountRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(
                discountService.setProductDiscount(productId, request, userId), "Product discount set"));
    }

    @DeleteMapping("/products/{productId}/discount")
    public ResponseEntity<ApiResponse<Void>> removeProductDiscount(@PathVariable UUID productId) {
        discountService.removeProductDiscount(productId);
        return ResponseEntity.ok(ApiResponse.success(null, "Product discount removed"));
    }

    @GetMapping("/preview")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> previewDiscount(
            @Valid @RequestBody CreateDiscountRequest request) {
        return ResponseEntity.ok(ApiResponse.success(discountService.previewDiscount(request)));
    }
}
