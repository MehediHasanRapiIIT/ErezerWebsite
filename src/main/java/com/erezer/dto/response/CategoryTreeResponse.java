package com.erezer.dto.response;

import java.util.List;
import java.util.UUID;

public record CategoryTreeResponse(
        UUID id,
        String name,
        String slug,
        String description,
        String imageUrl,
        Integer sortOrder,
        boolean isActive,
        long productCount,
        List<CategoryTreeResponse> children
) {
}
