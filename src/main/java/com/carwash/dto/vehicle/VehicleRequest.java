package com.carwash.dto.vehicle;

import com.carwash.enums.VehicleType;
import jakarta.validation.constraints.*;

public record VehicleRequest(
        @NotBlank(message = "License plate is required")
        @Size(min = 4, max = 10)
        String licensePlate,

        @NotBlank(message = "Brand is required")
        String brand,

        @NotBlank(message = "Model is required")
        String model,

        @NotNull(message = "Year is required")
        @Min(value = 1900) @Max(value = 2100)
        Integer year,

        @NotNull(message = "Vehicle type is required")
        VehicleType vehicleType,

        @NotNull(message = "Client ID is required")
        Long clientId
) {}
