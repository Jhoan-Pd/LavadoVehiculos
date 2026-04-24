package com.carwash.service.impl;

import com.carwash.dto.order.OrderItemRequest;
import com.carwash.dto.order.ServiceOrderRequest;
import com.carwash.dto.order.ServiceOrderResponse;
import com.carwash.dto.order.StatusUpdateRequest;
import com.carwash.entity.OrderItem;
import com.carwash.entity.ServiceCatalog;
import com.carwash.entity.ServiceOrder;
import com.carwash.entity.Vehicle;
import com.carwash.enums.OrderStatus;
import com.carwash.exception.BusinessRuleException;
import com.carwash.exception.InvalidStatusTransitionException;
import com.carwash.exception.ResourceNotFoundException;
import com.carwash.mapper.ServiceOrderMapper;
import com.carwash.repository.OrderItemRepository;
import com.carwash.repository.ServiceCatalogRepository;
import com.carwash.repository.ServiceOrderRepository;
import com.carwash.repository.VehicleRepository;
import com.carwash.service.ServiceOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServiceOrderServiceImpl implements ServiceOrderService {

    private final ServiceOrderRepository orderRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceCatalogRepository catalogRepository;
    private final OrderItemRepository itemRepository;
    private final ServiceOrderMapper orderMapper;

    // Valid forward transitions
    private static final java.util.Map<OrderStatus, OrderStatus> NEXT_STATUS = java.util.Map.of(
            OrderStatus.REGISTERED, OrderStatus.IN_PROCESS,
            OrderStatus.IN_PROCESS, OrderStatus.FINISHED,
            OrderStatus.FINISHED, OrderStatus.DELIVERED
    );
    private static final Set<OrderStatus> CANCELLABLE = Set.of(OrderStatus.REGISTERED, OrderStatus.IN_PROCESS);

    @Override
    @Transactional
    public ServiceOrderResponse create(ServiceOrderRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", request.vehicleId()));
        ServiceOrder order = ServiceOrder.builder()
                .vehicle(vehicle)
                .notes(request.notes())
                .build();
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceOrderResponse> findAll(OrderStatus status, Long vehicleId) {
        List<ServiceOrder> orders;
        if (status != null && vehicleId != null) {
            orders = orderRepository.findByStatusAndVehicleId(status, vehicleId);
        } else if (status != null) {
            orders = orderRepository.findByStatus(status);
        } else if (vehicleId != null) {
            orders = orderRepository.findByVehicleId(vehicleId);
        } else {
            orders = orderRepository.findAll();
        }
        return orders.stream().map(orderMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceOrderResponse findById(Long id) {
        ServiceOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOrder", id));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public ServiceOrderResponse updateStatus(Long id, StatusUpdateRequest request) {
        ServiceOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOrder", id));
        validateTransition(order.getStatus(), request.status());
        order.setStatus(request.status());
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public ServiceOrderResponse addItem(Long orderId, OrderItemRequest request) {
        ServiceOrder order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOrder", orderId));

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BusinessRuleException("Cannot add items to a " + order.getStatus() + " order");
        }

        ServiceCatalog catalog = catalogRepository.findById(request.serviceCatalogId())
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCatalog", request.serviceCatalogId()));

        BigDecimal discount = request.discount() != null ? request.discount() : BigDecimal.ZERO;

        OrderItem item = OrderItem.builder()
                .serviceOrder(order)
                .serviceCatalog(catalog)
                .quantity(request.quantity())
                .unitPrice(catalog.getBasePrice())
                .discount(discount)
                .build();

        order.getItems().add(itemRepository.save(item));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public ServiceOrderResponse removeItem(Long orderId, Long itemId) {
        ServiceOrder order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOrder", orderId));

        if (order.getStatus() != OrderStatus.REGISTERED) {
            throw new BusinessRuleException("Items can only be removed from REGISTERED orders");
        }

        OrderItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem", itemId));

        if (!item.getServiceOrder().getId().equals(orderId)) {
            throw new BusinessRuleException("Item does not belong to order " + orderId);
        }

        order.getItems().remove(item);
        itemRepository.delete(item);
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public ServiceOrderResponse cancel(Long id) {
        ServiceOrder order = orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOrder", id));

        if (!CANCELLABLE.contains(order.getStatus())) {
            throw new BusinessRuleException("Order can only be cancelled from REGISTERED or IN_PROCESS status");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    private void validateTransition(OrderStatus current, OrderStatus target) {
        if (target == OrderStatus.CANCELLED) {
            if (!CANCELLABLE.contains(current)) {
                throw new InvalidStatusTransitionException(current, target);
            }
            return;
        }
        OrderStatus expected = NEXT_STATUS.get(current);
        if (expected == null || expected != target) {
            throw new InvalidStatusTransitionException(current, target);
        }
    }
}
