package com.erezer.controller;

import com.erezer.dto.request.CategoryRequest;
import com.erezer.dto.request.ReorderRequest;
import com.erezer.dto.response.ApiResponse;
import com.erezer.dto.response.CategoryTreeResponse;
import com.erezer.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/categories")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryTreeResponse>>> getFullTree() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getFullTree()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryTreeResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(categoryService.createCategory(request), "Category created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryTreeResponse>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                categoryService.updateCategory(id, request), "Category updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Category deleted"));
    }

    @PatchMapping("/reorder")
    public ResponseEntity<ApiResponse<Void>> reorder(
            @RequestBody List<@Valid ReorderRequest> requests) {
        categoryService.reorderCategories(requests);
        return ResponseEntity.ok(ApiResponse.success(null, "Categories reordered"));
    }
}
