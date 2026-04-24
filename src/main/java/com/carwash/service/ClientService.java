package com.carwash.service;

import com.carwash.dto.client.ClientRequest;
import com.carwash.dto.client.ClientResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {
    ClientResponse create(ClientRequest request);
    Page<ClientResponse> findAll(Pageable pageable);
    ClientResponse findById(Long id);
    ClientResponse update(Long id, ClientRequest request);
    void softDelete(Long id);
}
