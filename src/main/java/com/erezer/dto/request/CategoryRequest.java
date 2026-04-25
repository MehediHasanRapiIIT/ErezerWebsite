package com.erezer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CategoryRequest(
        @NotBlank(message = "Category name is required")
        @Size(max = 100)
        String name,

        @Size(max = 120)
        String slug,

        String description,
        String imageUrl,
        UUID parentId,
        Integer sortOrder
) {
}
