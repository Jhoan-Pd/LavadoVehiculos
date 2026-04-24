package com.carwash.mapper;

import com.carwash.dto.order.OrderItemResponse;
import com.carwash.dto.order.ServiceOrderResponse;
import com.carwash.dto.payment.PaymentResponse;
import com.carwash.dto.vehicle.VehicleResponse;
import com.carwash.entity.OrderItem;
import com.carwash.entity.Payment;
import com.carwash.entity.ServiceOrder;
import com.carwash.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-23T22:56:01-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class ServiceOrderMapperImpl implements ServiceOrderMapper {

    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private PaymentMapper paymentMapper;

    @Override
    public ServiceOrderResponse toResponse(ServiceOrder order) {
        if ( order == null ) {
            return null;
        }

        Long id = null;
        VehicleResponse vehicle = null;
        OrderStatus status = null;
        LocalDateTime createdAt = null;
        LocalDateTime updatedAt = null;
        String notes = null;
        List<OrderItemResponse> items = null;
        List<PaymentResponse> payments = null;

        id = order.getId();
        vehicle = vehicleMapper.toResponse( order.getVehicle() );
        status = order.getStatus();
        createdAt = order.getCreatedAt();
        updatedAt = order.getUpdatedAt();
        notes = order.getNotes();
        items = orderItemListToOrderItemResponseList( order.getItems() );
        payments = paymentSetToPaymentResponseList( order.getPayments() );

        BigDecimal total = order.getTotal();
        BigDecimal paidAmount = order.getPaidAmount();
        BigDecimal remainingBalance = order.getRemainingBalance();

        ServiceOrderResponse serviceOrderResponse = new ServiceOrderResponse( id, vehicle, status, createdAt, updatedAt, notes, items, payments, total, paidAmount, remainingBalance );

        return serviceOrderResponse;
    }

    protected List<OrderItemResponse> orderItemListToOrderItemResponseList(List<OrderItem> list) {
        if ( list == null ) {
            return null;
        }

        List<OrderItemResponse> list1 = new ArrayList<OrderItemResponse>( list.size() );
        for ( OrderItem orderItem : list ) {
            list1.add( orderItemMapper.toResponse( orderItem ) );
        }

        return list1;
    }

    protected List<PaymentResponse> paymentSetToPaymentResponseList(Set<Payment> set) {
        if ( set == null ) {
            return null;
        }

        List<PaymentResponse> list = new ArrayList<PaymentResponse>( set.size() );
        for ( Payment payment : set ) {
            list.add( paymentMapper.toResponse( payment ) );
        }

        return list;
    }
}
