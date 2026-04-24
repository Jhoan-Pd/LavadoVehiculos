package com.carwash.service;

import com.carwash.dto.catalog.ServiceCatalogRequest;
import com.carwash.dto.catalog.ServiceCatalogResponse;

import java.util.List;

public interface ServiceCatalogService {
    ServiceCatalogResponse create(ServiceCatalogRequest request);
    List<ServiceCatalogResponse> findAllActive();
    ServiceCatalogResponse update(Long id, ServiceCatalogRequest request);
    ServiceCatalogResponse toggle(Long id);
}
