package com.erezer.repository;

import com.erezer.entity.Product;
import com.erezer.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>,
        JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlugAndDeletedAtIsNull(String slug);

    boolean existsBySlug(String slug);

    Page<Product> findByCategoryIdAndStatusAndDeletedAtIsNull(
            UUID categoryId, ProductStatus status, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.status = 'ACTIVE' AND p.deletedAt IS NULL")
    Page<Product> findActiveByCategoryId(UUID categoryId, Pageable pageable);

    Page<Product> findByFeaturedTrueAndStatusAndDeletedAtIsNull(
            ProductStatus status, Pageable pageable);

    Page<Product> findByCategoryIdAndStatusAndDeletedAtIsNullAndIdNot(
            UUID categoryId, ProductStatus status, UUID excludeId, Pageable pageable);

    @Query(value = """
            SELECT * FROM products
            WHERE deleted_at IS NULL
              AND status = 'ACTIVE'
              AND search_vector @@ plainto_tsquery('english', :query)
            ORDER BY ts_rank(search_vector, plainto_tsquery('english', :query)) DESC
            """, nativeQuery = true)
    Page<Product> fullTextSearch(String query, Pageable pageable);
}
