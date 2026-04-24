package com.carwash.mapper;

import com.carwash.dto.vehicle.VehicleRequest;
import com.carwash.dto.vehicle.VehicleResponse;
import com.carwash.entity.Client;
import com.carwash.entity.Vehicle;
import com.carwash.enums.VehicleType;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-23T22:56:01-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class VehicleMapperImpl implements VehicleMapper {

    @Override
    public Vehicle toEntity(VehicleRequest request) {
        if ( request == null ) {
            return null;
        }

        Vehicle.VehicleBuilder vehicle = Vehicle.builder();

        vehicle.brand( request.brand() );
        vehicle.licensePlate( request.licensePlate() );
        vehicle.model( request.model() );
        vehicle.vehicleType( request.vehicleType() );
        vehicle.year( request.year() );

        return vehicle.build();
    }

    @Override
    public VehicleResponse toResponse(Vehicle vehicle) {
        if ( vehicle == null ) {
            return null;
        }

        Long clientId = null;
        String clientName = null;
        Long id = null;
        String licensePlate = null;
        String brand = null;
        String model = null;
        Integer year = null;
        VehicleType vehicleType = null;

        clientId = vehicleClientId( vehicle );
        clientName = vehicleClientFullName( vehicle );
        id = vehicle.getId();
        licensePlate = vehicle.getLicensePlate();
        brand = vehicle.getBrand();
        model = vehicle.getModel();
        year = vehicle.getYear();
        vehicleType = vehicle.getVehicleType();

        VehicleResponse vehicleResponse = new VehicleResponse( id, licensePlate, brand, model, year, vehicleType, clientId, clientName );

        return vehicleResponse;
    }

    private Long vehicleClientId(Vehicle vehicle) {
        if ( vehicle == null ) {
            return null;
        }
        Client client = vehicle.getClient();
        if ( client == null ) {
            return null;
        }
        Long id = client.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String vehicleClientFullName(Vehicle vehicle) {
        if ( vehicle == null ) {
            return null;
        }
        Client client = vehicle.getClient();
        if ( client == null ) {
            return null;
        }
        String fullName = client.getFullName();
        if ( fullName == null ) {
            return null;
        }
        return fullName;
    }
}
