package com.erezer.service.impl;

import com.erezer.dto.request.CreateCouponRequest;
import com.erezer.dto.response.CouponResponse;
import com.erezer.dto.response.CouponUsageResponse;
import com.erezer.dto.response.CouponValidationResult;
import com.erezer.entity.Coupon;
import com.erezer.entity.CouponType;
import com.erezer.exception.BusinessRuleException;
import com.erezer.exception.DuplicateResourceException;
import com.erezer.exception.ResourceNotFoundException;
import com.erezer.repository.CouponRepository;
import com.erezer.repository.CouponUsageRepository;
import com.erezer.repository.UserRepository;
import com.erezer.service.CouponService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final UserRepository userRepository;

    public CouponServiceImpl(CouponRepository couponRepository,
                             CouponUsageRepository couponUsageRepository,
                             UserRepository userRepository) {
        this.couponRepository = couponRepository;
        this.couponUsageRepository = couponUsageRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public CouponValidationResult validateAndApply(String code, UUID userId, BigDecimal cartTotal) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new BusinessRuleException("Invalid coupon code"));

        Instant now = Instant.now();

        if (!coupon.isActive()) {
            throw new BusinessRuleException("Invalid coupon code");
        }
        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) {
            throw new BusinessRuleException("Coupon is not yet active");
        }
        if (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil())) {
            throw new BusinessRuleException("Coupon has expired");
        }
        if (coupon.getMaxUses() != null
                && couponUsageRepository.countByCouponId(coupon.getId()) >= coupon.getMaxUses()) {
            throw new BusinessRuleException("Coupon is no longer available");
        }
        if (couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), userId)
                >= coupon.getMaxUsesPerUser()) {
            throw new BusinessRuleException("You have already used this coupon");
        }
        if (coupon.getMinOrderAmount() != null
                && cartTotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BusinessRuleException("Minimum order of BDT "
                    + coupon.getMinOrderAmount() + " required");
        }
        if (coupon.getCouponType() == CouponType.FIRST_ORDER) {
            // FIRST_ORDER: reject if user has any prior usage of any coupon
            // (simplified: check if user has any coupon usage at all)
            boolean hasOrders = couponUsageRepository.findAll().stream()
                    .anyMatch(u -> u.getUser().getId().equals(userId));
            if (hasOrders) {
                throw new BusinessRuleException("This coupon is only for first-time buyers");
            }
        }

        BigDecimal discountAmount = computeDiscount(coupon, cartTotal);
        BigDecimal finalAmount = cartTotal.subtract(discountAmount).max(BigDecimal.ZERO);

        // Atomically increment used_count via optimistic locking (@Version on Coupon)
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);

        return new CouponValidationResult(code, discountAmount, finalAmount,
                "Coupon applied successfully");
    }

    @Override
    public List<CouponResponse> getAllCoupons() {
        return couponRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public CouponResponse getById(UUID id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional
    public CouponResponse createCoupon(CreateCouponRequest request, UUID createdBy) {
        if (couponRepository.existsByCode(request.code().toUpperCase())) {
            throw new DuplicateResourceException("Coupon code already exists: " + request.code());
        }
        Coupon coupon = new Coupon();
        coupon.setCode(request.code().toUpperCase());
        coupon.setCreatedBy(createdBy);
        applyFields(coupon, request);
        return toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public CouponResponse updateCoupon(UUID id, CreateCouponRequest request) {
        Coupon coupon = findById(id);
        applyFields(coupon, request);
        return toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public CouponResponse toggleCoupon(UUID id) {
        Coupon coupon = findById(id);
        coupon.setActive(!coupon.isActive());
        return toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public void deleteCoupon(UUID id) {
        Coupon coupon = findById(id);
        long usages = couponUsageRepository.countByCouponId(id);
        if (usages > 0) {
            // Has been used — deactivate instead of hard delete
            coupon.setActive(false);
            couponRepository.save(coupon);
        } else {
            couponRepository.delete(coupon);
        }
    }

    @Override
    public List<CouponUsageResponse> getCouponUsages(UUID couponId) {
        return couponUsageRepository.findAllByCouponId(couponId).stream()
                .map(u -> new CouponUsageResponse(
                        u.getId(),
                        u.getUser().getId(),
                        u.getUser().getEmail(),
                        u.getOrderId(),
                        u.getUsedAt()))
                .toList();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private BigDecimal computeDiscount(Coupon coupon, BigDecimal cartTotal) {
        return switch (coupon.getCouponType()) {
            case PERCENTAGE -> {
                BigDecimal pct = cartTotal.multiply(coupon.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                yield coupon.getMaxDiscount() != null ? pct.min(coupon.getMaxDiscount()) : pct;
            }
            case FIXED_AMOUNT, FIRST_ORDER -> coupon.getDiscountValue().min(cartTotal);
            case FREE_SHIPPING -> BigDecimal.ZERO; // shipping handled at order level
            case BUY_X_GET_Y -> coupon.getDiscountValue().min(cartTotal);
        };
    }

    private void applyFields(Coupon coupon, CreateCouponRequest req) {
        coupon.setCouponType(req.couponType());
        coupon.setDiscountValue(req.discountValue());
        coupon.setMaxDiscount(req.maxDiscount());
        coupon.setMinOrderAmount(req.minOrderAmount());
        coupon.setMaxUses(req.maxUses());
        coupon.setMaxUsesPerUser(req.maxUsesPerUser());
        coupon.setValidFrom(req.validFrom());
        coupon.setValidUntil(req.validUntil());
    }

    private Coupon findById(UUID id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
    }

    private CouponResponse toResponse(Coupon c) {
        return new CouponResponse(c.getId(), c.getCode(), c.getCouponType(),
                c.getDiscountValue(), c.getMaxDiscount(), c.getMinOrderAmount(),
                c.getMaxUses(), c.getMaxUsesPerUser(), c.getUsedCount(),
                c.getValidFrom(), c.getValidUntil(), c.isActive(), c.getCreatedAt());
    }
}
