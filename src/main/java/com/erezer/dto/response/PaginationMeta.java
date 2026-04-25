package com.erezer.dto.response;

public record PaginationMeta(
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
