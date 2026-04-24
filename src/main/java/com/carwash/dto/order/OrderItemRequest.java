package com.carwash.dto.order;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record OrderItemRequest(
        @NotNull(message = "Service catalog ID is required")
        Long serviceCatalogId,

        @NotNull @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity,

        @DecimalMin(value = "0.00", message = "Discount cannot be negative")
        BigDecimal discount
) {}
