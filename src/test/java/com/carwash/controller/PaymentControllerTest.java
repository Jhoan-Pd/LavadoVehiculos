package com.carwash.controller;

import com.carwash.dto.payment.PaymentRequest;
import com.carwash.enums.PaymentMethod;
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
class PaymentControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void shouldListPaymentsForOrder() throws Exception {
        mockMvc.perform(get("/api/v1/payments/order/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldRejectPaymentForNonFinishedOrder() throws Exception {
        // Order 2 is REGISTERED, not FINISHED
        PaymentRequest req = new PaymentRequest(new BigDecimal("15000"), PaymentMethod.CASH, null);
        mockMvc.perform(post("/api/v1/payments/order/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void shouldRejectPaymentExceedingBalance() throws Exception {
        // Order 1 is FINISHED with total=110000, paid=110000 → remaining=0
        PaymentRequest req = new PaymentRequest(new BigDecimal("1000"), PaymentMethod.CASH, null);
        mockMvc.perform(post("/api/v1/payments/order/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void shouldReturn404ForPaymentsOfNonExistentOrder() throws Exception {
        mockMvc.perform(get("/api/v1/payments/order/999"))
                .andExpect(status().isNotFound());
    }
}
