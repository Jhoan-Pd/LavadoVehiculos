package com.carwash.dto.vehicle;

import com.carwash.enums.VehicleType;

public record VehicleResponse(
        Long id,
        String licensePlate,
        String brand,
        String model,
        Integer year,
        VehicleType vehicleType,
        Long clientId,
        String clientName
) {}
