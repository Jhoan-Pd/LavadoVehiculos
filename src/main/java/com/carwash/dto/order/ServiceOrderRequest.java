package com.carwash.dto.order;

import jakarta.validation.constraints.NotNull;

public record ServiceOrderRequest(
        @NotNull(message = "Vehicle ID is required")
        Long vehicleId,

        String notes
) {}
