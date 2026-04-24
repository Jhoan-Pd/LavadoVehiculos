package com.carwash.mapper;

import com.carwash.dto.client.ClientRequest;
import com.carwash.dto.client.ClientResponse;
import com.carwash.dto.vehicle.VehicleResponse;
import com.carwash.entity.Client;
import com.carwash.entity.Vehicle;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-23T22:56:02-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class ClientMapperImpl implements ClientMapper {

    @Autowired
    private VehicleMapper vehicleMapper;

    @Override
    public Client toEntity(ClientRequest request) {
        if ( request == null ) {
            return null;
        }

        Client.ClientBuilder client = Client.builder();

        client.email( request.email() );
        client.fullName( request.fullName() );
        client.phone( request.phone() );

        client.active( true );

        return client.build();
    }

    @Override
    public ClientResponse toResponse(Client client) {
        if ( client == null ) {
            return null;
        }

        Long id = null;
        String fullName = null;
        String email = null;
        String phone = null;
        LocalDateTime createdAt = null;
        boolean active = false;
        List<VehicleResponse> vehicles = null;

        id = client.getId();
        fullName = client.getFullName();
        email = client.getEmail();
        phone = client.getPhone();
        createdAt = client.getCreatedAt();
        active = client.isActive();
        vehicles = vehicleListToVehicleResponseList( client.getVehicles() );

        ClientResponse clientResponse = new ClientResponse( id, fullName, email, phone, createdAt, active, vehicles );

        return clientResponse;
    }

    @Override
    public void updateEntity(ClientRequest request, Client client) {
        if ( request == null ) {
            return;
        }

        if ( request.email() != null ) {
            client.setEmail( request.email() );
        }
        if ( request.fullName() != null ) {
            client.setFullName( request.fullName() );
        }
        if ( request.phone() != null ) {
            client.setPhone( request.phone() );
        }
    }

    protected List<VehicleResponse> vehicleListToVehicleResponseList(List<Vehicle> list) {
        if ( list == null ) {
            return null;
        }

        List<VehicleResponse> list1 = new ArrayList<VehicleResponse>( list.size() );
        for ( Vehicle vehicle : list ) {
            list1.add( vehicleMapper.toResponse( vehicle ) );
        }

        return list1;
    }
}
