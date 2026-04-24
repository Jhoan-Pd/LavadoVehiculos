package com.carwash.mapper;

import com.carwash.dto.client.ClientRequest;
import com.carwash.dto.client.ClientResponse;
import com.carwash.entity.Client;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {VehicleMapper.class})
public interface ClientMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "vehicles", ignore = true)
    Client toEntity(ClientRequest request);

    ClientResponse toResponse(Client client);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "vehicles", ignore = true)
    void updateEntity(ClientRequest request, @MappingTarget Client client);
}
