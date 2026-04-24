package com.carwash.mapper;

import com.carwash.dto.order.OrderItemResponse;
import com.carwash.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(target = "serviceCatalogId", source = "serviceCatalog.id")
    @Mapping(target = "serviceName", source = "serviceCatalog.name")
    @Mapping(target = "subtotal", expression = "java(item.getSubtotal())")
    OrderItemResponse toResponse(OrderItem item);
}
