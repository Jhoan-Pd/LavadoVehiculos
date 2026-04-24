package com.carwash.mapper;

import com.carwash.dto.vehicle.VehicleRequest;
import com.carwash.dto.vehicle.VehicleResponse;
import com.carwash.entity.Vehicle;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "orders", ignore = true)
    Vehicle toEntity(VehicleRequest request);

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "clientName", source = "client.fullName")
    VehicleResponse toResponse(Vehicle vehicle);
}
