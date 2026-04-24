package com.carwash.mapper;

import com.carwash.dto.catalog.ServiceCatalogRequest;
import com.carwash.dto.catalog.ServiceCatalogResponse;
import com.carwash.entity.ServiceCatalog;
import com.carwash.enums.ServiceType;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-23T22:56:02-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class ServiceCatalogMapperImpl implements ServiceCatalogMapper {

    @Override
    public ServiceCatalog toEntity(ServiceCatalogRequest request) {
        if ( request == null ) {
            return null;
        }

        ServiceCatalog.ServiceCatalogBuilder serviceCatalog = ServiceCatalog.builder();

        serviceCatalog.basePrice( request.basePrice() );
        serviceCatalog.description( request.description() );
        serviceCatalog.name( request.name() );
        serviceCatalog.serviceType( request.serviceType() );

        serviceCatalog.active( true );

        return serviceCatalog.build();
    }

    @Override
    public ServiceCatalogResponse toResponse(ServiceCatalog serviceCatalog) {
        if ( serviceCatalog == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        String description = null;
        ServiceType serviceType = null;
        BigDecimal basePrice = null;
        boolean active = false;

        id = serviceCatalog.getId();
        name = serviceCatalog.getName();
        description = serviceCatalog.getDescription();
        serviceType = serviceCatalog.getServiceType();
        basePrice = serviceCatalog.getBasePrice();
        active = serviceCatalog.isActive();

        ServiceCatalogResponse serviceCatalogResponse = new ServiceCatalogResponse( id, name, description, serviceType, basePrice, active );

        return serviceCatalogResponse;
    }

    @Override
    public void updateEntity(ServiceCatalogRequest request, ServiceCatalog catalog) {
        if ( request == null ) {
            return;
        }

        if ( request.basePrice() != null ) {
            catalog.setBasePrice( request.basePrice() );
        }
        if ( request.description() != null ) {
            catalog.setDescription( request.description() );
        }
        if ( request.name() != null ) {
            catalog.setName( request.name() );
        }
        if ( request.serviceType() != null ) {
            catalog.setServiceType( request.serviceType() );
        }
    }
}
