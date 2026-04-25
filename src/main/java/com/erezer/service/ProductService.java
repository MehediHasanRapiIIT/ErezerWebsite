package com.erezer.service;

import com.erezer.dto.request.CreateProductRequest;
import com.erezer.dto.request.CreateVariantRequest;
import com.erezer.dto.request.UpdateProductRequest;
import com.erezer.dto.request.UpdateVariantRequest;
import com.erezer.dto.response.ProductResponse;
import com.erezer.dto.response.VariantResponse;
import com.erezer.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ProductService {
    Page<ProductResponse> listProducts(String categorySlug, String gender, String brand,
                                       BigDecimal minPrice, BigDecimal maxPrice,
                                       Boolean featured, Boolean inStock, Pageable pageable);

    ProductResponse getBySlug(String slug);

    Page<ProductResponse> search(String query, Pageable pageable);

    List<ProductResponse> getFeatured();

    List<ProductResponse> getRelated(UUID productId);

    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse updateProduct(UUID id, UpdateProductRequest request);

    ProductResponse updateStatus(UUID id, ProductStatus status);

    void softDelete(UUID id);

    ProductResponse uploadImage(UUID productId, MultipartFile file);

    void deleteImage(UUID productId, UUID imageId);

    VariantResponse addVariant(UUID productId, CreateVariantRequest request);

    VariantResponse updateVariant(UUID variantId, UpdateVariantRequest request);

    VariantResponse adjustStock(UUID variantId, int delta);
}
