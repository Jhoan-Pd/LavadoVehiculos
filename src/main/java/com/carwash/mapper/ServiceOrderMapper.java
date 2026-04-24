package com.carwash.mapper;

import com.carwash.dto.order.ServiceOrderResponse;
import com.carwash.entity.ServiceOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {VehicleMapper.class, OrderItemMapper.class, PaymentMapper.class})
public interface ServiceOrderMapper {

    @Mapping(target = "total", expression = "java(order.getTotal())")
    @Mapping(target = "paidAmount", expression = "java(order.getPaidAmount())")
    @Mapping(target = "remainingBalance", expression = "java(order.getRemainingBalance())")
    ServiceOrderResponse toResponse(ServiceOrder order);
}
