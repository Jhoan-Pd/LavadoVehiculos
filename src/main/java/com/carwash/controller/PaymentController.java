package com.carwash.controller;

import com.carwash.dto.payment.PaymentRequest;
import com.carwash.dto.payment.PaymentResponse;
import com.carwash.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment registration endpoints")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/order/{orderId}")
    @Operation(summary = "Register a payment for a finished order")
    public ResponseEntity<PaymentResponse> register(
            @PathVariable Long orderId, @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.register(orderId, request));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "List payments for an order")
    public ResponseEntity<List<PaymentResponse>> findByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.findByOrderId(orderId));
    }
}
