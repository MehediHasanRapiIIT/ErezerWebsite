package com.erezer.mapper;

import com.erezer.dto.response.ProductImageResponse;
import com.erezer.dto.response.ProductResponse;
import com.erezer.dto.response.VariantResponse;
import com.erezer.entity.Product;
import com.erezer.entity.ProductImage;
import com.erezer.entity.ProductVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface ProductMapper {

    @Mapping(target = "pricing", ignore = true)
    @Mapping(target = "category", source = "category")
    @Mapping(target = "variants", source = "variants")
    @Mapping(target = "images", source = "images")
    ProductResponse toResponse(Product product);

    // Lombok boolean isActive field → getter isActive() → MapStruct property "active"
    @Mapping(target = "isActive", source = "active")
    @Mapping(target = "images", source = "images")
    VariantResponse toVariantResponse(ProductVariant variant);

    // Lombok boolean isPrimary field → getter isPrimary() → MapStruct property "primary"
    @Mapping(target = "isPrimary", source = "primary")
    ProductImageResponse toImageResponse(ProductImage image);

    List<VariantResponse> toVariantResponses(List<ProductVariant> variants);

    List<ProductImageResponse> toImageResponses(List<ProductImage> images);
}
