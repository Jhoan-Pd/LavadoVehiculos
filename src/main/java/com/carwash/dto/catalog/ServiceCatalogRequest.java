package com.carwash.dto.catalog;

import com.carwash.enums.ServiceType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ServiceCatalogRequest(
        @NotBlank(message = "Service name is required")
        String name,

        String description,

        @NotNull(message = "Service type is required")
        ServiceType serviceType,

        @NotNull(message = "Base price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        BigDecimal basePrice
) {}
