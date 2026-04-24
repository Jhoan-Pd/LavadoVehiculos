package com.carwash.dto.order;

import com.carwash.dto.payment.PaymentResponse;
import com.carwash.dto.vehicle.VehicleResponse;
import com.carwash.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ServiceOrderResponse(
        Long id,
        VehicleResponse vehicle,
        OrderStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String notes,
        List<OrderItemResponse> items,
        List<PaymentResponse> payments,
        BigDecimal total,
        BigDecimal paidAmount,
        BigDecimal remainingBalance
) {}
