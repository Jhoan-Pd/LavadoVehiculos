package com.carwash.mapper;

import com.carwash.dto.catalog.ServiceCatalogRequest;
import com.carwash.dto.catalog.ServiceCatalogResponse;
import com.carwash.entity.ServiceCatalog;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ServiceCatalogMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    ServiceCatalog toEntity(ServiceCatalogRequest request);

    ServiceCatalogResponse toResponse(ServiceCatalog serviceCatalog);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(ServiceCatalogRequest request, @MappingTarget ServiceCatalog catalog);
}
