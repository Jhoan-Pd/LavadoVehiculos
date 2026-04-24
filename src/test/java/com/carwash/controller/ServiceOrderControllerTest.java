package com.carwash.controller;

import com.carwash.dto.order.OrderItemRequest;
import com.carwash.dto.order.ServiceOrderRequest;
import com.carwash.dto.order.StatusUpdateRequest;
import com.carwash.enums.OrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class ServiceOrderControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void shouldCreateOrder() throws Exception {
        ServiceOrderRequest req = new ServiceOrderRequest(1L, "Test order");
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REGISTERED"));
    }

    @Test
    void shouldListOrders() throws Exception {
        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldFilterOrdersByStatus() throws Exception {
        mockMvc.perform(get("/api/v1/orders").param("status", "REGISTERED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldGetOrderById() throws Exception {
        mockMvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.total").exists());
    }

    @Test
    void shouldAddItemToOrder() throws Exception {
        OrderItemRequest req = new OrderItemRequest(1L, 2, BigDecimal.ZERO);
        mockMvc.perform(post("/api/v1/orders/2/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectAddingItemToCancelledOrder() throws Exception {
        // Cancel order 2 first
        mockMvc.perform(post("/api/v1/orders/2/cancel")).andExpect(status().isOk());

        OrderItemRequest req = new OrderItemRequest(1L, 1, BigDecimal.ZERO);
        mockMvc.perform(post("/api/v1/orders/2/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void shouldAdvanceOrderStatus() throws Exception {
        StatusUpdateRequest req = new StatusUpdateRequest(OrderStatus.IN_PROCESS);
        mockMvc.perform(patch("/api/v1/orders/2/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROCESS"));
    }

    @Test
    void shouldRejectInvalidStatusTransition() throws Exception {
        // Try REGISTERED -> FINISHED (skipping IN_PROCESS)
        StatusUpdateRequest req = new StatusUpdateRequest(OrderStatus.FINISHED);
        mockMvc.perform(patch("/api/v1/orders/2/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void shouldCancelOrder() throws Exception {
        mockMvc.perform(post("/api/v1/orders/2/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
