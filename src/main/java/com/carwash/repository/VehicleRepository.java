package com.carwash.repository;

import com.carwash.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByClientId(Long clientId);
    boolean existsByLicensePlate(String licensePlate);

    @Query("SELECT v FROM Vehicle v JOIN FETCH v.client WHERE v.id = :id")
    Optional<Vehicle> findByIdWithClient(@Param("id") Long id);
}
