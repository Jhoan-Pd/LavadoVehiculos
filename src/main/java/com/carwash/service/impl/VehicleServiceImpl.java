package com.carwash.service.impl;

import com.carwash.dto.vehicle.VehicleRequest;
import com.carwash.dto.vehicle.VehicleResponse;
import com.carwash.entity.Client;
import com.carwash.entity.Vehicle;
import com.carwash.exception.BusinessRuleException;
import com.carwash.exception.ResourceNotFoundException;
import com.carwash.mapper.VehicleMapper;
import com.carwash.repository.ClientRepository;
import com.carwash.repository.VehicleRepository;
import com.carwash.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final VehicleMapper vehicleMapper;

    @Override
    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        if (vehicleRepository.existsByLicensePlate(request.licensePlate())) {
            throw new BusinessRuleException("License plate already registered: " + request.licensePlate());
        }
        Client client = clientRepository.findByIdAndActiveTrue(request.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.clientId()));
        Vehicle vehicle = vehicleMapper.toEntity(request);
        vehicle.setClient(client);
        return vehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll() {
        return vehicleRepository.findAll().stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        Vehicle vehicle = vehicleRepository.findByIdWithClient(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleMapper.toResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> findByClientId(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResourceNotFoundException("Client", clientId);
        }
        return vehicleRepository.findByClientId(clientId).stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }
}
