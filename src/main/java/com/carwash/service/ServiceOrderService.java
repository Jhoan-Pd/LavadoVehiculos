package com.carwash.service;

import com.carwash.dto.order.OrderItemRequest;
import com.carwash.dto.order.ServiceOrderRequest;
import com.carwash.dto.order.ServiceOrderResponse;
import com.carwash.dto.order.StatusUpdateRequest;
import com.carwash.enums.OrderStatus;

import java.util.List;

public interface ServiceOrderService {
    ServiceOrderResponse create(ServiceOrderRequest request);
    List<ServiceOrderResponse> findAll(OrderStatus status, Long vehicleId);
    ServiceOrderResponse findById(Long id);
    ServiceOrderResponse updateStatus(Long id, StatusUpdateRequest request);
    ServiceOrderResponse addItem(Long orderId, OrderItemRequest request);
    ServiceOrderResponse removeItem(Long orderId, Long itemId);
    ServiceOrderResponse cancel(Long id);
}
