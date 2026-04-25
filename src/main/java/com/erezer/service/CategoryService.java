package com.erezer.service;

import com.erezer.dto.request.CategoryRequest;
import com.erezer.dto.request.ReorderRequest;
import com.erezer.dto.response.CategoryTreeResponse;
import com.erezer.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    List<CategoryTreeResponse> getFullTree();

    CategoryTreeResponse createCategory(CategoryRequest request);

    CategoryTreeResponse updateCategory(UUID id, CategoryRequest request);

    void deleteCategory(UUID id);

    Page<ProductResponse> getProductsByCategory(String slug, Pageable pageable);

    void reorderCategories(List<ReorderRequest> requests);
}
