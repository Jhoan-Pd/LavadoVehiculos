package com.carwash.repository;

import com.carwash.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Page<Client> findByActiveTrue(Pageable pageable);
    Optional<Client> findByIdAndActiveTrue(Long id);
    boolean existsByEmail(String email);
}
