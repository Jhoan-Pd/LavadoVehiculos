package com.carwash.mapper;

import com.carwash.dto.payment.PaymentRequest;
import com.carwash.dto.payment.PaymentResponse;
import com.carwash.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "serviceOrder", ignore = true)
    @Mapping(target = "paidAt", ignore = true)
    Payment toEntity(PaymentRequest request);

    @Mapping(target = "serviceOrderId", source = "serviceOrder.id")
    PaymentResponse toResponse(Payment payment);
}
