package com.erezer.controller;

import com.erezer.dto.request.*;
import com.erezer.dto.response.ApiResponse;
import com.erezer.dto.response.ProductResponse;
import com.erezer.dto.response.VariantResponse;
import com.erezer.entity.ProductStatus;
import com.erezer.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/products")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(productService.createProduct(request), "Product created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                productService.updateProduct(id, request), "Product updated"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStatus(
            @PathVariable UUID id,
            @RequestParam ProductStatus status) {
        return ResponseEntity.ok(ApiResponse.success(
                productService.updateStatus(id, status), "Status updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable UUID id) {
        productService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Product archived"));
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProductResponse>> uploadImage(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(productService.uploadImage(id, file), "Image uploaded"));
    }

    @DeleteMapping("/{id}/images/{imgId}")
    public ResponseEntity<ApiResponse<Void>> deleteImage(
            @PathVariable UUID id,
            @PathVariable UUID imgId) {
        productService.deleteImage(id, imgId);
        return ResponseEntity.ok(ApiResponse.success(null, "Image deleted"));
    }

    @PostMapping("/{id}/variants")
    public ResponseEntity<ApiResponse<VariantResponse>> addVariant(
            @PathVariable UUID id,
            @Valid @RequestBody CreateVariantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(productService.addVariant(id, request), "Variant added"));
    }

    @PutMapping("/variants/{id}")
    public ResponseEntity<ApiResponse<VariantResponse>> updateVariant(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateVariantRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                productService.updateVariant(id, request), "Variant updated"));
    }

    @PatchMapping("/variants/{id}/stock")
    public ResponseEntity<ApiResponse<VariantResponse>> adjustStock(
            @PathVariable UUID id,
            @Valid @RequestBody StockAdjustRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                productService.adjustStock(id, request.delta()), "Stock adjusted"));
    }
}
