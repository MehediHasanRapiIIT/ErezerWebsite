package com.erezer.service.impl;

import com.erezer.dto.request.CreateProductRequest;
import com.erezer.dto.request.CreateVariantRequest;
import com.erezer.dto.request.UpdateProductRequest;
import com.erezer.dto.request.UpdateVariantRequest;
import com.erezer.dto.response.PricingDTO;
import com.erezer.dto.response.ProductResponse;
import com.erezer.dto.response.VariantResponse;
import com.erezer.entity.*;
import com.erezer.exception.BusinessRuleException;
import com.erezer.exception.DuplicateResourceException;
import com.erezer.exception.ResourceNotFoundException;
import com.erezer.mapper.ProductMapper;
import com.erezer.repository.CategoryRepository;
import com.erezer.repository.ProductImageRepository;
import com.erezer.repository.ProductRepository;
import com.erezer.repository.ProductVariantRepository;
import com.erezer.service.DiscountResolutionService;
import com.erezer.service.MinioService;
import com.erezer.service.ProductService;
import com.erezer.util.SlugGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductImageRepository imageRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final DiscountResolutionService discountResolutionService;
    private final MinioService minioService;
    private final SlugGenerator slugGenerator;

    @Value("${minio.bucket.products}")
    private String productsBucket;

    public ProductServiceImpl(ProductRepository productRepository,
                              ProductVariantRepository variantRepository,
                              ProductImageRepository imageRepository,
                              CategoryRepository categoryRepository,
                              ProductMapper productMapper,
                              DiscountResolutionService discountResolutionService,
                              MinioService minioService,
                              SlugGenerator slugGenerator) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.imageRepository = imageRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
        this.discountResolutionService = discountResolutionService;
        this.minioService = minioService;
        this.slugGenerator = slugGenerator;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProducts(String categorySlug, String gender, String brand,
                                              BigDecimal minPrice, BigDecimal maxPrice,
                                              Boolean featured, Boolean inStock, Pageable pageable) {
        // Use specification-based filtering
        return productRepository.findAll(
                ProductSpecifications.build(categorySlug, gender, brand, minPrice, maxPrice, featured, inStock),
                pageable
        ).map(this::toResponseWithPricing);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getBySlug(String slug) {
        Product product = productRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "slug", slug));
        return toResponseWithPricing(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String query, Pageable pageable) {
        return productRepository.fullTextSearch(query, pageable)
                .map(this::toResponseWithPricing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getFeatured() {
        return productRepository
                .findByFeaturedTrueAndStatusAndDeletedAtIsNull(ProductStatus.ACTIVE, PageRequest.of(0, 20))
                .map(this::toResponseWithPricing)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getRelated(UUID productId) {
        Product product = findById(productId);
        return productRepository.findByCategoryIdAndStatusAndDeletedAtIsNullAndIdNot(
                        product.getCategory().getId(), ProductStatus.ACTIVE, productId, PageRequest.of(0, 8))
                .map(this::toResponseWithPricing)
                .toList();
    }

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        if (request.basePrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Base price cannot be negative");
        }
        Category category = findCategory(request.categoryId());
        String slug = resolveSlug(request.slug(), request.name());

        Product product = new Product();
        product.setName(request.name());
        product.setSlug(slug);
        product.setDescription(request.description());
        product.setShortDescription(request.shortDescription());
        product.setBasePrice(request.basePrice());
        product.setCategory(category);
        product.setBrand(request.brand());
        product.setGender(request.gender());
        product.setStatus(request.status() != null ? request.status() : ProductStatus.DRAFT);
        product.setFeatured(request.featured());
        product.setTags(request.tags());

        Product saved = productRepository.save(product);

        if (request.variants() != null) {
            request.variants().forEach(v -> createVariantForProduct(saved, v));
        }

        return toResponseWithPricing(productRepository.findById(saved.getId()).orElseThrow());
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(UUID id, UpdateProductRequest request) {
        Product product = findById(id);
        if (request.name() != null) product.setName(request.name());
        if (request.description() != null) product.setDescription(request.description());
        if (request.shortDescription() != null) product.setShortDescription(request.shortDescription());
        if (request.basePrice() != null) {
            if (request.basePrice().compareTo(BigDecimal.ZERO) < 0)
                throw new BusinessRuleException("Base price cannot be negative");
            product.setBasePrice(request.basePrice());
        }
        if (request.categoryId() != null) product.setCategory(findCategory(request.categoryId()));
        if (request.brand() != null) product.setBrand(request.brand());
        if (request.gender() != null) product.setGender(request.gender());
        if (request.tags() != null) product.setTags(request.tags());
        product.setFeatured(request.featured());
        return toResponseWithPricing(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateStatus(UUID id, ProductStatus status) {
        Product product = findById(id);
        product.setStatus(status);
        return toResponseWithPricing(productRepository.save(product));
    }

    @Override
    @Transactional
    public void softDelete(UUID id) {
        Product product = findById(id);
        product.setDeletedAt(Instant.now());
        product.setStatus(ProductStatus.ARCHIVED);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public ProductResponse uploadImage(UUID productId, MultipartFile file) {
        Product product = findById(productId);
        String url = minioService.upload(file, productsBucket);
        ProductImage image = new ProductImage();
        image.setProduct(product);
        image.setImageUrl(url);
        image.setAltText(product.getName());
        boolean isFirst = imageRepository.findAllByProductId(productId).isEmpty();
        image.setPrimary(isFirst);
        imageRepository.save(image);
        return toResponseWithPricing(productRepository.findById(productId).orElseThrow());
    }

    @Override
    @Transactional
    public void deleteImage(UUID productId, UUID imageId) {
        ProductImage image = imageRepository.findByIdAndProductId(imageId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Image", "id", imageId));
        // Extract object name from URL for MinIO deletion
        String url = image.getImageUrl();
        String objectName = url.substring(url.lastIndexOf('/') + 1);
        minioService.delete(productsBucket, objectName);
        imageRepository.delete(image);
    }

    @Override
    @Transactional
    public VariantResponse addVariant(UUID productId, CreateVariantRequest request) {
        Product product = findById(productId);
        if (variantRepository.existsBySku(request.sku())) {
            throw new DuplicateResourceException("SKU already exists: " + request.sku());
        }
        ProductVariant variant = createVariantForProduct(product, request);
        return productMapper.toVariantResponse(variant);
    }

    @Override
    @Transactional
    public VariantResponse updateVariant(UUID variantId, UpdateVariantRequest request) {
        ProductVariant variant = findVariant(variantId);
        if (request.size() != null) variant.setSize(request.size());
        if (request.color() != null) variant.setColor(request.color());
        if (request.colorHex() != null) variant.setColorHex(request.colorHex());
        if (request.additionalPrice() != null) variant.setAdditionalPrice(request.additionalPrice());
        if (request.isActive() != null) variant.setActive(request.isActive());
        return productMapper.toVariantResponse(variantRepository.save(variant));
    }

    @Override
    @Transactional
    public VariantResponse adjustStock(UUID variantId, int delta) {
        ProductVariant variant = findVariant(variantId);
        int newQty = variant.getStockQuantity() + delta;
        if (newQty < 0) {
            throw new BusinessRuleException("Stock cannot go below 0. Current: "
                    + variant.getStockQuantity() + ", delta: " + delta);
        }
        variant.setStockQuantity(newQty);
        return productMapper.toVariantResponse(variantRepository.save(variant));
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private ProductResponse toResponseWithPricing(Product product) {
        PricingDTO pricing = discountResolutionService.resolve(product);
        ProductResponse base = productMapper.toResponse(product);
        return new ProductResponse(
                base.id(), base.name(), base.slug(), base.shortDescription(),
                base.brand(), base.gender(), base.status(), base.featured(),
                base.tags(), base.category(), pricing,
                base.variants(), base.images(), base.createdAt());
    }

    private ProductVariant createVariantForProduct(Product product, CreateVariantRequest req) {
        if (variantRepository.existsBySku(req.sku())) {
            throw new DuplicateResourceException("SKU already exists: " + req.sku());
        }
        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setSku(req.sku());
        variant.setSize(req.size());
        variant.setColor(req.color());
        variant.setColorHex(req.colorHex());
        variant.setStockQuantity(req.stockQuantity());
        variant.setAdditionalPrice(req.additionalPrice() != null ? req.additionalPrice() : BigDecimal.ZERO);
        return variantRepository.save(variant);
    }

    private String resolveSlug(String requestedSlug, String name) {
        if (requestedSlug != null && !requestedSlug.isBlank()) {
            if (productRepository.existsBySlug(requestedSlug)) {
                throw new DuplicateResourceException("Product slug already exists: " + requestedSlug);
            }
            return requestedSlug;
        }
        return slugGenerator.generateUnique(name, productRepository::existsBySlug);
    }

    private Product findById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    private ProductVariant findVariant(UUID id) {
        return variantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", id));
    }

    private Category findCategory(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }
}
