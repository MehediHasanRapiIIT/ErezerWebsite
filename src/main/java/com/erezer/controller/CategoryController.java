package com.erezer.controller;

import com.erezer.dto.response.ApiResponse;
import com.erezer.dto.response.CategoryTreeResponse;
import com.erezer.dto.response.PaginationMeta;
import com.erezer.dto.response.ProductResponse;
import com.erezer.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryTreeResponse>>> getFullTree() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getFullTree()));
    }

    @GetMapping("/{slug}/products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ProductResponse> result = categoryService.getProductsByCategory(
                slug, PageRequest.of(page, size));
        PaginationMeta meta = new PaginationMeta(
                result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), "Products retrieved", meta));
    }
}
