package com.carwash.mapper;

import com.carwash.dto.payment.PaymentRequest;
import com.carwash.dto.payment.PaymentResponse;
import com.carwash.entity.Payment;
import com.carwash.entity.ServiceOrder;
import com.carwash.enums.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-23T22:56:01-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class PaymentMapperImpl implements PaymentMapper {

    @Override
    public Payment toEntity(PaymentRequest request) {
        if ( request == null ) {
            return null;
        }

        Payment.PaymentBuilder payment = Payment.builder();

        payment.amount( request.amount() );
        payment.paymentMethod( request.paymentMethod() );
        payment.reference( request.reference() );

        return payment.build();
    }

    @Override
    public PaymentResponse toResponse(Payment payment) {
        if ( payment == null ) {
            return null;
        }

        Long serviceOrderId = null;
        Long id = null;
        BigDecimal amount = null;
        PaymentMethod paymentMethod = null;
        LocalDateTime paidAt = null;
        String reference = null;

        serviceOrderId = paymentServiceOrderId( payment );
        id = payment.getId();
        amount = payment.getAmount();
        paymentMethod = payment.getPaymentMethod();
        paidAt = payment.getPaidAt();
        reference = payment.getReference();

        PaymentResponse paymentResponse = new PaymentResponse( id, serviceOrderId, amount, paymentMethod, paidAt, reference );

        return paymentResponse;
    }

    private Long paymentServiceOrderId(Payment payment) {
        if ( payment == null ) {
            return null;
        }
        ServiceOrder serviceOrder = payment.getServiceOrder();
        if ( serviceOrder == null ) {
            return null;
        }
        Long id = serviceOrder.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
