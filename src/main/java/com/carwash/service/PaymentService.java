package com.carwash.service;

import com.carwash.dto.payment.PaymentRequest;
import com.carwash.dto.payment.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse register(Long orderId, PaymentRequest request);
    List<PaymentResponse> findByOrderId(Long orderId);
}
