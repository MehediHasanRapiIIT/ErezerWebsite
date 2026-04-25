package com.erezer.service.impl;

import com.erezer.dto.response.PricingDTO;
import com.erezer.entity.DiscountRule;
import com.erezer.entity.DiscountType;
import com.erezer.entity.Product;
import com.erezer.repository.DiscountRuleRepository;
import com.erezer.service.DiscountResolutionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DiscountResolutionServiceImpl implements DiscountResolutionService {

    private final DiscountRuleRepository discountRuleRepository;

    public DiscountResolutionServiceImpl(DiscountRuleRepository discountRuleRepository) {
        this.discountRuleRepository = discountRuleRepository;
    }

    @Override
    public PricingDTO resolve(Product product) {
        Instant now = Instant.now();
        BigDecimal basePrice = product.getBasePrice();

        // Priority 1: product-level discount
        Optional<DiscountRule> productDiscount = discountRuleRepository
                .findActiveProductDiscount(product.getId(), now);
        if (productDiscount.isPresent()) {
            return applyDiscount(basePrice, productDiscount.get());
        }

        // Priority 2: category-level discount (check minProductPrice)
        List<UUID> categoryIds = List.of(product.getCategory().getId());
        Optional<DiscountRule> categoryDiscount = discountRuleRepository
                .findActiveCategoryDiscount(categoryIds, now);
        if (categoryDiscount.isPresent()) {
            DiscountRule rule = categoryDiscount.get();
            if (rule.getMinProductPrice() == null
                    || basePrice.compareTo(rule.getMinProductPrice()) >= 0) {
                return applyDiscount(basePrice, rule);
            }
        }

        // Priority 3: global discount
        Optional<DiscountRule> globalDiscount = discountRuleRepository
                .findActiveGlobalDiscount(now);
        if (globalDiscount.isPresent()) {
            DiscountRule rule = globalDiscount.get();
            if (rule.getMinProductPrice() == null
                    || basePrice.compareTo(rule.getMinProductPrice()) >= 0) {
                return applyDiscount(basePrice, rule);
            }
        }

        return PricingDTO.noDiscount(basePrice);
    }

    private PricingDTO applyDiscount(BigDecimal basePrice, DiscountRule rule) {
        BigDecimal discountAmount;

        if (rule.getDiscountType() == DiscountType.PERCENTAGE) {
            discountAmount = basePrice
                    .multiply(rule.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (rule.getMaxDiscountAmount() != null) {
                discountAmount = discountAmount.min(rule.getMaxDiscountAmount());
            }
        } else {
            discountAmount = rule.getDiscountValue();
        }

        BigDecimal discountedPrice = basePrice.subtract(discountAmount).max(BigDecimal.ZERO);
        BigDecimal savings = basePrice.subtract(discountedPrice);

        int discountPct;
        if (rule.getDiscountType() == DiscountType.PERCENTAGE) {
            discountPct = rule.getDiscountValue().intValue();
        } else {
            discountPct = savings.multiply(BigDecimal.valueOf(100))
                    .divide(basePrice, 0, RoundingMode.HALF_UP).intValue();
        }

        return new PricingDTO(
                basePrice,
                discountedPrice,
                discountPct,
                savings,
                rule.getName(),
                rule.getEndDate()
        );
    }
}
