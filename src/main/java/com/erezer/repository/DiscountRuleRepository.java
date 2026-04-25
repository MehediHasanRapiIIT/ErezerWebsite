package com.erezer.repository;

import com.erezer.entity.DiscountRule;
import com.erezer.entity.DiscountScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DiscountRuleRepository extends JpaRepository<DiscountRule, UUID> {

    @Query("""
            SELECT d FROM DiscountRule d
            WHERE d.scope = 'PRODUCT'
              AND d.productId = :productId
              AND d.active = true
              AND (d.startDate IS NULL OR d.startDate <= :now)
              AND (d.endDate IS NULL OR d.endDate >= :now)
            ORDER BY d.createdAt DESC
            LIMIT 1
            """)
    Optional<DiscountRule> findActiveProductDiscount(UUID productId, Instant now);

    @Query("""
            SELECT d FROM DiscountRule d
            WHERE d.scope = 'CATEGORY'
              AND d.categoryId IN :categoryIds
              AND d.active = true
              AND (d.startDate IS NULL OR d.startDate <= :now)
              AND (d.endDate IS NULL OR d.endDate >= :now)
            ORDER BY d.createdAt DESC
            LIMIT 1
            """)
    Optional<DiscountRule> findActiveCategoryDiscount(List<UUID> categoryIds, Instant now);

    @Query("""
            SELECT d FROM DiscountRule d
            WHERE d.scope = 'GLOBAL'
              AND d.active = true
              AND (d.startDate IS NULL OR d.startDate <= :now)
              AND (d.endDate IS NULL OR d.endDate >= :now)
            ORDER BY d.createdAt DESC
            LIMIT 1
            """)
    Optional<DiscountRule> findActiveGlobalDiscount(Instant now);

    List<DiscountRule> findByScope(DiscountScope scope);

    @Query("""
            SELECT d FROM DiscountRule d
            WHERE d.active = true
              AND (d.startDate IS NULL OR d.startDate <= :now)
              AND (d.endDate IS NULL OR d.endDate >= :now)
            """)
    List<DiscountRule> findAllActive(Instant now);
}
