package com.carwash.service.impl;

import com.carwash.dto.catalog.ServiceCatalogRequest;
import com.carwash.dto.catalog.ServiceCatalogResponse;
import com.carwash.entity.ServiceCatalog;
import com.carwash.exception.ResourceNotFoundException;
import com.carwash.mapper.ServiceCatalogMapper;
import com.carwash.repository.ServiceCatalogRepository;
import com.carwash.service.ServiceCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceCatalogServiceImpl implements ServiceCatalogService {

    private final ServiceCatalogRepository catalogRepository;
    private final ServiceCatalogMapper catalogMapper;

    @Override
    @Transactional
    public ServiceCatalogResponse create(ServiceCatalogRequest request) {
        ServiceCatalog catalog = catalogMapper.toEntity(request);
        return catalogMapper.toResponse(catalogRepository.save(catalog));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceCatalogResponse> findAllActive() {
        return catalogRepository.findByActiveTrue().stream()
                .map(catalogMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ServiceCatalogResponse update(Long id, ServiceCatalogRequest request) {
        ServiceCatalog catalog = catalogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCatalog", id));
        catalogMapper.updateEntity(request, catalog);
        return catalogMapper.toResponse(catalogRepository.save(catalog));
    }

    @Override
    @Transactional
    public ServiceCatalogResponse toggle(Long id) {
        ServiceCatalog catalog = catalogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCatalog", id));
        catalog.setActive(!catalog.isActive());
        return catalogMapper.toResponse(catalogRepository.save(catalog));
    }
}
