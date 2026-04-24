package com.carwash.controller;

import com.carwash.dto.catalog.ServiceCatalogRequest;
import com.carwash.enums.ServiceType;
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
class ServiceCatalogControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void shouldCreateService() throws Exception {
        ServiceCatalogRequest req = new ServiceCatalogRequest(
                "Premium Detailing", "Full detail package", ServiceType.DETAILING, new BigDecimal("120000"));
        mockMvc.perform(post("/api/v1/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Premium Detailing"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldListActiveServices() throws Exception {
        mockMvc.perform(get("/api/v1/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldUpdateService() throws Exception {
        ServiceCatalogRequest req = new ServiceCatalogRequest(
                "Basic Wash Updated", "Updated description", ServiceType.BASIC_WASH, new BigDecimal("18000"));
        mockMvc.perform(put("/api/v1/services/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Basic Wash Updated"));
    }

    @Test
    void shouldToggleServiceStatus() throws Exception {
        mockMvc.perform(patch("/api/v1/services/1/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
