package com.carwash.controller;

import com.carwash.dto.order.OrderItemRequest;
import com.carwash.dto.order.ServiceOrderRequest;
import com.carwash.dto.order.ServiceOrderResponse;
import com.carwash.dto.order.StatusUpdateRequest;
import com.carwash.enums.OrderStatus;
import com.carwash.service.ServiceOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Service Orders", description = "Order lifecycle management")
public class ServiceOrderController {

    private final ServiceOrderService orderService;

    @PostMapping
    @Operation(summary = "Create a new service order")
    public ResponseEntity<ServiceOrderResponse> create(@Valid @RequestBody ServiceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(request));
    }

    @GetMapping
    @Operation(summary = "List orders, optionally filtered by status and/or vehicleId")
    public ResponseEntity<List<ServiceOrderResponse>> findAll(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Long vehicleId) {
        return ResponseEntity.ok(orderService.findAll(status, vehicleId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full order detail")
    public ResponseEntity<ServiceOrderResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Advance order status")
    public ResponseEntity<ServiceOrderResponse> updateStatus(
            @PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateStatus(id, request));
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Add an item to an order")
    public ResponseEntity<ServiceOrderResponse> addItem(
            @PathVariable Long id, @Valid @RequestBody OrderItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.addItem(id, request));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @Operation(summary = "Remove an item from a REGISTERED order")
    public ResponseEntity<ServiceOrderResponse> removeItem(
            @PathVariable Long id, @PathVariable Long itemId) {
        return ResponseEntity.ok(orderService.removeItem(id, itemId));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order")
    public ResponseEntity<ServiceOrderResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancel(id));
    }
}
