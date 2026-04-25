package com.erezer.service;

import com.erezer.dto.request.CreateDiscountRequest;
import com.erezer.dto.response.DiscountResponse;
import com.erezer.dto.response.ProductResponse;

import java.util.List;
import java.util.UUID;

public interface DiscountService {
    List<DiscountResponse> getAllDiscounts();

    List<DiscountResponse> getActiveDiscounts();

    DiscountResponse getById(UUID id);

    DiscountResponse createDiscount(CreateDiscountRequest request, UUID createdBy);

    DiscountResponse updateDiscount(UUID id, CreateDiscountRequest request);

    DiscountResponse toggleDiscount(UUID id);

    void deleteDiscount(UUID id);

    DiscountResponse setGlobalDiscount(CreateDiscountRequest request, UUID createdBy);

    DiscountResponse setCategoryDiscount(UUID catId, CreateDiscountRequest request, UUID createdBy);

    DiscountResponse setProductDiscount(UUID productId, CreateDiscountRequest request, UUID createdBy);

    void removeProductDiscount(UUID productId);

    List<ProductResponse> previewDiscount(CreateDiscountRequest request);
}
