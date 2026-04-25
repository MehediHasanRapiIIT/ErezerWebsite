package com.erezer.service.impl;

import com.erezer.dto.request.CreateDiscountRequest;
import com.erezer.dto.response.DiscountResponse;
import com.erezer.dto.response.ProductResponse;
import com.erezer.entity.DiscountRule;
import com.erezer.entity.DiscountScope;
import com.erezer.exception.BusinessRuleException;
import com.erezer.exception.ResourceNotFoundException;
import com.erezer.repository.DiscountRuleRepository;
import com.erezer.repository.ProductRepository;
import com.erezer.service.DiscountResolutionService;
import com.erezer.service.DiscountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class DiscountServiceImpl implements DiscountService {

    private static final Logger log = LoggerFactory.getLogger(DiscountServiceImpl.class);

    private final DiscountRuleRepository discountRuleRepository;
    private final ProductRepository productRepository;
    private final DiscountResolutionService discountResolutionService;

    public DiscountServiceImpl(DiscountRuleRepository discountRuleRepository,
                               ProductRepository productRepository,
                               DiscountResolutionService discountResolutionService) {
        this.discountRuleRepository = discountRuleRepository;
        this.productRepository = productRepository;
        this.discountResolutionService = discountResolutionService;
    }

    @Override
    public List<DiscountResponse> getAllDiscounts() {
        return discountRuleRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<DiscountResponse> getActiveDiscounts() {
        return discountRuleRepository.findAllActive(Instant.now()).stream().map(this::toResponse).toList();
    }

    @Override
    public DiscountResponse getById(UUID id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional
    public DiscountResponse createDiscount(CreateDiscountRequest request, UUID createdBy) {
        validateScopeConstraints(request);
        DiscountRule rule = buildRule(request, createdBy);
        return toResponse(discountRuleRepository.save(rule));
    }

    @Override
    @Transactional
    public DiscountResponse updateDiscount(UUID id, CreateDiscountRequest request) {
        DiscountRule rule = findById(id);
        applyFields(rule, request);
        return toResponse(discountRuleRepository.save(rule));
    }

    @Override
    @Transactional
    public DiscountResponse toggleDiscount(UUID id) {
        DiscountRule rule = findById(id);
        rule.setActive(!rule.isActive());
        return toResponse(discountRuleRepository.save(rule));
    }

    @Override
    @Transactional
    public void deleteDiscount(UUID id) {
        DiscountRule rule = findById(id);
        discountRuleRepository.delete(rule);
    }

    @Override
    @Transactional
    public DiscountResponse setGlobalDiscount(CreateDiscountRequest request, UUID createdBy) {
        // Deactivate existing global discount first
        discountRuleRepository.findByScope(DiscountScope.GLOBAL)
                .forEach(r -> {
                    r.setActive(false);
                    discountRuleRepository.save(r);
                });
        CreateDiscountRequest globalReq = new CreateDiscountRequest(
                request.name(), DiscountScope.GLOBAL, null, null,
                request.discountType(), request.discountValue(), request.maxDiscountAmount(),
                request.minProductPrice(), false, request.startDate(), request.endDate());
        return createDiscount(globalReq, createdBy);
    }

    @Override
    @Transactional
    public DiscountResponse setCategoryDiscount(UUID catId, CreateDiscountRequest request, UUID createdBy) {
        CreateDiscountRequest catReq = new CreateDiscountRequest(
                request.name(), DiscountScope.CATEGORY, catId, null,
                request.discountType(), request.discountValue(), request.maxDiscountAmount(),
                request.minProductPrice(), request.applyToSubCats(), request.startDate(), request.endDate());
        return createDiscount(catReq, createdBy);
    }

    @Override
    @Transactional
    public DiscountResponse setProductDiscount(UUID productId, CreateDiscountRequest request, UUID createdBy) {
        CreateDiscountRequest prodReq = new CreateDiscountRequest(
                request.name(), DiscountScope.PRODUCT, null, productId,
                request.discountType(), request.discountValue(), request.maxDiscountAmount(),
                request.minProductPrice(), false, request.startDate(), request.endDate());
        return createDiscount(prodReq, createdBy);
    }

    @Override
    @Transactional
    public void removeProductDiscount(UUID productId) {
        discountRuleRepository.findAll().stream()
                .filter(r -> r.getScope() == DiscountScope.PRODUCT
                        && productId.equals(r.getProductId()) && r.isActive())
                .forEach(r -> {
                    r.setActive(false);
                    discountRuleRepository.save(r);
                });
    }

    @Override
    public List<ProductResponse> previewDiscount(CreateDiscountRequest request) {
        // Return up to 20 affected products with new pricing applied
        return productRepository.findAll(PageRequest.of(0, 20)).stream()
                .map(p -> {
                    var base = discountResolutionService.resolve(p);
                    return new ProductResponse(p.getId(), p.getName(), p.getSlug(),
                            p.getShortDescription(), p.getBrand(), p.getGender(), p.getStatus(),
                            p.isFeatured(), p.getTags(), null, base, List.of(), List.of(), p.getCreatedAt());
                }).toList();
    }

    @Scheduled(cron = "0 0 * * * *")
    public void logExpiringDiscounts() {
        Instant in24h = Instant.now().plus(24, ChronoUnit.HOURS);
        discountRuleRepository.findAllActive(Instant.now()).stream()
                .filter(r -> r.getEndDate() != null && r.getEndDate().isBefore(in24h))
                .forEach(r -> log.warn("Discount '{}' (id={}) expires at {}", r.getName(), r.getId(), r.getEndDate()));
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private DiscountRule buildRule(CreateDiscountRequest req, UUID createdBy) {
        DiscountRule rule = new DiscountRule();
        rule.setCreatedBy(createdBy);
        applyFields(rule, req);
        return rule;
    }

    private void applyFields(DiscountRule rule, CreateDiscountRequest req) {
        rule.setName(req.name());
        rule.setScope(req.scope());
        rule.setCategoryId(req.categoryId());
        rule.setProductId(req.productId());
        rule.setDiscountType(req.discountType());
        rule.setDiscountValue(req.discountValue());
        rule.setMaxDiscountAmount(req.maxDiscountAmount());
        rule.setMinProductPrice(req.minProductPrice());
        rule.setApplyToSubCats(req.applyToSubCats());
        rule.setStartDate(req.startDate());
        rule.setEndDate(req.endDate());
        rule.setActive(true);
    }

    private void validateScopeConstraints(CreateDiscountRequest req) {
        if (req.scope() == DiscountScope.PRODUCT && req.productId() == null) {
            throw new BusinessRuleException("productId is required for PRODUCT scope discount");
        }
        if (req.scope() == DiscountScope.CATEGORY && req.categoryId() == null) {
            throw new BusinessRuleException("categoryId is required for CATEGORY scope discount");
        }
        if (req.scope() == DiscountScope.GLOBAL
                && (req.productId() != null || req.categoryId() != null)) {
            throw new BusinessRuleException("GLOBAL scope discount must not have productId or categoryId");
        }
    }

    private DiscountRule findById(UUID id) {
        return discountRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DiscountRule", "id", id));
    }

    private DiscountResponse toResponse(DiscountRule r) {
        return new DiscountResponse(r.getId(), r.getName(), r.getScope(), r.getCategoryId(),
                r.getProductId(), r.getDiscountType(), r.getDiscountValue(),
                r.getMaxDiscountAmount(), r.getMinProductPrice(), r.isApplyToSubCats(),
                r.getStartDate(), r.getEndDate(), r.isActive(), r.getCreatedAt());
    }
}
