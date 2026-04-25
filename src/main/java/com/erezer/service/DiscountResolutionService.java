package com.erezer.service;

import com.erezer.dto.response.PricingDTO;
import com.erezer.entity.Product;

public interface DiscountResolutionService {
    PricingDTO resolve(Product product);
}
