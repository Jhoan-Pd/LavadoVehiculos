package com.carwash.dto.order;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long serviceCatalogId,
        String serviceName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal discount,
        BigDecimal subtotal
) {}
