package com.carwash.service;

import com.carwash.dto.vehicle.VehicleRequest;
import com.carwash.dto.vehicle.VehicleResponse;

import java.util.List;

public interface VehicleService {
    VehicleResponse create(VehicleRequest request);
    List<VehicleResponse> findAll();
    VehicleResponse findById(Long id);
    List<VehicleResponse> findByClientId(Long clientId);
}
