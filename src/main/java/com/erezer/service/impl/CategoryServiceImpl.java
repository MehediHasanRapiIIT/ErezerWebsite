package com.erezer.service.impl;

import com.erezer.dto.request.CategoryRequest;
import com.erezer.dto.request.ReorderRequest;
import com.erezer.dto.response.CategoryTreeResponse;
import com.erezer.dto.response.ProductResponse;
import com.erezer.entity.Category;
import com.erezer.exception.BusinessRuleException;
import com.erezer.exception.DuplicateResourceException;
import com.erezer.exception.ResourceNotFoundException;
import com.erezer.mapper.CategoryMapper;
import com.erezer.repository.CategoryRepository;
import com.erezer.repository.ProductRepository;
import com.erezer.service.CategoryService;
import com.erezer.util.SlugGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;
    private final SlugGenerator slugGenerator;

    public CategoryServiceImpl(CategoryRepository categoryRepository,
                               ProductRepository productRepository,
                               CategoryMapper categoryMapper,
                               SlugGenerator slugGenerator) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.categoryMapper = categoryMapper;
        this.slugGenerator = slugGenerator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryTreeResponse> getFullTree() {
        List<Category> all = categoryRepository.findAll();
        Map<UUID, Long> productCounts = all.stream()
                .collect(Collectors.toMap(
                        Category::getId,
                        c -> categoryRepository.countActiveProductsByCategoryId(c.getId())
                ));
        List<Category> roots = all.stream()
                .filter(c -> c.getParent() == null)
                .sorted((a, b) -> Integer.compare(
                        a.getSortOrder() == null ? 0 : a.getSortOrder(),
                        b.getSortOrder() == null ? 0 : b.getSortOrder()))
                .toList();
        return roots.stream()
                .map(root -> buildTree(root, all, productCounts))
                .toList();
    }

    @Override
    @Transactional
    public CategoryTreeResponse createCategory(CategoryRequest request) {
        String slug = resolveSlug(request);
        if (categoryRepository.existsBySlug(slug)) {
            throw new DuplicateResourceException("Category slug already exists: " + slug);
        }
        Category category = new Category();
        applyFields(category, request, slug);
        return toResponse(categoryRepository.save(category), 0L);
    }

    @Override
    @Transactional
    public CategoryTreeResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = findById(id);
        String slug = request.slug() != null ? request.slug() : slugGenerator.generate(request.name());
        if (!slug.equals(category.getSlug()) && categoryRepository.existsBySlug(slug)) {
            throw new DuplicateResourceException("Category slug already exists: " + slug);
        }
        applyFields(category, request, slug);
        long count = categoryRepository.countActiveProductsByCategoryId(id);
        return toResponse(categoryRepository.save(category), count);
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {
        Category category = findById(id);
        long activeProducts = categoryRepository.countActiveProductsByCategoryId(id);
        if (activeProducts > 0) {
            throw new BusinessRuleException("Cannot delete category with " + activeProducts + " active products");
        }
        long activeChildren = categoryRepository.countByParentIdAndActiveTrue(id);
        if (activeChildren > 0) {
            throw new BusinessRuleException("Cannot delete category with active child categories");
        }
        categoryRepository.delete(category);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(String slug, Pageable pageable) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "slug", slug));
        return productRepository.findActiveByCategoryId(category.getId(), pageable)
                .map(p -> new ProductResponse(
                        p.getId(), p.getName(), p.getSlug(), p.getShortDescription(),
                        p.getBrand(), p.getGender(), p.getStatus(), p.isFeatured(),
                        p.getTags(), null,
                        com.erezer.dto.response.PricingDTO.noDiscount(p.getBasePrice()),
                        List.of(), List.of(), p.getCreatedAt()));
    }

    @Override
    @Transactional
    public void reorderCategories(List<ReorderRequest> requests) {
        requests.forEach(r -> {
            categoryRepository.findById(r.id()).ifPresent(cat -> {
                cat.setSortOrder(r.sortOrder());
                categoryRepository.save(cat);
            });
        });
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private CategoryTreeResponse buildTree(Category node, List<Category> all,
                                           Map<UUID, Long> productCounts) {
        List<CategoryTreeResponse> children = all.stream()
                .filter(c -> c.getParent() != null && c.getParent().getId().equals(node.getId()))
                .sorted((a, b) -> Integer.compare(
                        a.getSortOrder() == null ? 0 : a.getSortOrder(),
                        b.getSortOrder() == null ? 0 : b.getSortOrder()))
                .map(child -> buildTree(child, all, productCounts))
                .toList();

        return new CategoryTreeResponse(
                node.getId(), node.getName(), node.getSlug(), node.getDescription(),
                node.getImageUrl(), node.getSortOrder(), node.isActive(),
                productCounts.getOrDefault(node.getId(), 0L), children);
    }

    private CategoryTreeResponse toResponse(Category category, long productCount) {
        return new CategoryTreeResponse(
                category.getId(), category.getName(), category.getSlug(),
                category.getDescription(), category.getImageUrl(), category.getSortOrder(),
                category.isActive(), productCount, List.of());
    }

    private void applyFields(Category category, CategoryRequest request, String slug) {
        category.setName(request.name());
        category.setSlug(slug);
        category.setDescription(request.description());
        category.setImageUrl(request.imageUrl());
        category.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
        if (request.parentId() != null) {
            category.setParent(findById(request.parentId()));
        } else {
            category.setParent(null);
        }
    }

    private String resolveSlug(CategoryRequest request) {
        return (request.slug() != null && !request.slug().isBlank())
                ? request.slug()
                : slugGenerator.generate(request.name());
    }

    private Category findById(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }
}
