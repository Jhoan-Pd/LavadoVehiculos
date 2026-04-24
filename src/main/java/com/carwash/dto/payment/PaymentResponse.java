package com.carwash.dto.payment;

import com.carwash.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long serviceOrderId,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        LocalDateTime paidAt,
        String reference
) {}
