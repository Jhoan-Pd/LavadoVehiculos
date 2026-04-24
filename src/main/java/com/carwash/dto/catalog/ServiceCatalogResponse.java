package com.carwash.dto.catalog;

import com.carwash.enums.ServiceType;

import java.math.BigDecimal;

public record ServiceCatalogResponse(
        Long id,
        String name,
        String description,
        ServiceType serviceType,
        BigDecimal basePrice,
        boolean active
) {}
