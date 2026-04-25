package com.erezer.mapper;

import com.erezer.dto.response.CategoryTreeResponse;
import com.erezer.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "productCount", constant = "0L")
    @Mapping(target = "children", ignore = true)
    // Lombok boolean isActive field → getter isActive() → MapStruct property "active"
    @Mapping(target = "isActive", source = "active")
    CategoryTreeResponse toResponse(Category category);
}
