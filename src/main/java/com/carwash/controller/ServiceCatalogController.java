package com.carwash.controller;

import com.carwash.dto.catalog.ServiceCatalogRequest;
import com.carwash.dto.catalog.ServiceCatalogResponse;
import com.carwash.service.ServiceCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@Tag(name = "Service Catalog", description = "Wash service catalog management")
public class ServiceCatalogController {

    private final ServiceCatalogService catalogService;

    @PostMapping
    @Operation(summary = "Create a new service")
    public ResponseEntity<ServiceCatalogResponse> create(@Valid @RequestBody ServiceCatalogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.create(request));
    }

    @GetMapping
    @Operation(summary = "List all active services")
    public ResponseEntity<List<ServiceCatalogResponse>> findAllActive() {
        return ResponseEntity.ok(catalogService.findAllActive());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a service")
    public ResponseEntity<ServiceCatalogResponse> update(
            @PathVariable Long id, @Valid @RequestBody ServiceCatalogRequest request) {
        return ResponseEntity.ok(catalogService.update(id, request));
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle service active/inactive")
    public ResponseEntity<ServiceCatalogResponse> toggle(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.toggle(id));
    }
}
