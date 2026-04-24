package com.carwash.controller;

import com.carwash.dto.vehicle.VehicleRequest;
import com.carwash.enums.VehicleType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class VehicleControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void shouldCreateVehicle() throws Exception {
        VehicleRequest req = new VehicleRequest("NEW001", "BMW", "X5", 2023, VehicleType.CAR, 1L);
        mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.licensePlate").value("NEW001"))
                .andExpect(jsonPath("$.clientId").value(1));
    }

    @Test
    void shouldListAllVehicles() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldGetVehicleById() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldGetVehiclesByClient() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles/client/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturn404ForNonExistentVehicle() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDuplicateLicensePlate() throws Exception {
        VehicleRequest req = new VehicleRequest("ABC123", "Ford", "Focus", 2021, VehicleType.CAR, 1L);
        mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }
}
