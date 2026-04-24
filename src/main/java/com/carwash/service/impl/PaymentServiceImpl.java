package com.carwash.service.impl;

import com.carwash.dto.payment.PaymentRequest;
import com.carwash.dto.payment.PaymentResponse;
import com.carwash.entity.Payment;
import com.carwash.entity.ServiceOrder;
import com.carwash.enums.OrderStatus;
import com.carwash.exception.BusinessRuleException;
import com.carwash.exception.ResourceNotFoundException;
import com.carwash.mapper.PaymentMapper;
import com.carwash.repository.PaymentRepository;
import com.carwash.repository.ServiceOrderRepository;
import com.carwash.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ServiceOrderRepository orderRepository;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public PaymentResponse register(Long orderId, PaymentRequest request) {
        ServiceOrder order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOrder", orderId));

        if (order.getStatus() != OrderStatus.FINISHED) {
            throw new BusinessRuleException("Payment can only be registered for FINISHED orders");
        }
        if (request.amount().compareTo(order.getRemainingBalance()) > 0) {
            throw new BusinessRuleException(
                    "Payment amount exceeds remaining balance of " + order.getRemainingBalance());
        }

        Payment payment = paymentMapper.toEntity(request);
        payment.setServiceOrder(order);
        return paymentMapper.toResponse(paymentRepository.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> findByOrderId(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("ServiceOrder", orderId);
        }
        return paymentRepository.findByServiceOrderId(orderId).stream()
                .map(paymentMapper::toResponse)
                .toList();
    }
}
