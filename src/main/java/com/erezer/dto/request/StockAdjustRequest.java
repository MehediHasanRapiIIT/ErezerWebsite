package com.erezer.dto.request;

import jakarta.validation.constraints.NotNull;

public record StockAdjustRequest(
        @NotNull Integer delta  // positive = add, negative = subtract, 0 = set absolute
) {
}
