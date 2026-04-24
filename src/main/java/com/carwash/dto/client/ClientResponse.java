package com.carwash.dto.client;

import com.carwash.dto.vehicle.VehicleResponse;

import java.time.LocalDateTime;
import java.util.List;

public record ClientResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        LocalDateTime createdAt,
        boolean active,
        List<VehicleResponse> vehicles
) {}
