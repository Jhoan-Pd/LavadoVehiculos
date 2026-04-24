package com.carwash.mapper;

import com.carwash.dto.order.OrderItemResponse;
import com.carwash.entity.OrderItem;
import com.carwash.entity.ServiceCatalog;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-23T22:56:02-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class OrderItemMapperImpl implements OrderItemMapper {

    @Override
    public OrderItemResponse toResponse(OrderItem item) {
        if ( item == null ) {
            return null;
        }

        Long serviceCatalogId = null;
        String serviceName = null;
        Long id = null;
        Integer quantity = null;
        BigDecimal unitPrice = null;
        BigDecimal discount = null;

        serviceCatalogId = itemServiceCatalogId( item );
        serviceName = itemServiceCatalogName( item );
        id = item.getId();
        quantity = item.getQuantity();
        unitPrice = item.getUnitPrice();
        discount = item.getDiscount();

        BigDecimal subtotal = item.getSubtotal();

        OrderItemResponse orderItemResponse = new OrderItemResponse( id, serviceCatalogId, serviceName, quantity, unitPrice, discount, subtotal );

        return orderItemResponse;
    }

    private Long itemServiceCatalogId(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }
        ServiceCatalog serviceCatalog = orderItem.getServiceCatalog();
        if ( serviceCatalog == null ) {
            return null;
        }
        Long id = serviceCatalog.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String itemServiceCatalogName(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }
        ServiceCatalog serviceCatalog = orderItem.getServiceCatalog();
        if ( serviceCatalog == null ) {
            return null;
        }
        String name = serviceCatalog.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }
}
