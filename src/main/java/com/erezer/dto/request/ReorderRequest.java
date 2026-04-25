package com.erezer.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReorderRequest(
        @NotNull UUID id,
        @NotNull Integer sortOrder
) {
}
