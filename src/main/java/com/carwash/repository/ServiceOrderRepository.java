package com.carwash.repository;

import com.carwash.entity.ServiceOrder;
import com.carwash.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {

    List<ServiceOrder> findByStatus(OrderStatus status);

    List<ServiceOrder> findByVehicleId(Long vehicleId);

    List<ServiceOrder> findByStatusAndVehicleId(OrderStatus status, Long vehicleId);

    @Query("""
            SELECT o FROM ServiceOrder o
            JOIN FETCH o.vehicle v
            JOIN FETCH v.client
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.serviceCatalog
            WHERE o.id = :id
            """)
    Optional<ServiceOrder> findByIdWithDetails(@Param("id") Long id);
}
