package com.apisouq.backend.features.marktplace.controller;

import com.apisouq.backend.features.marktplace.dto.ApiDetailsDTO;
import com.apisouq.backend.features.marktplace.service.MarketPlaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MarketPlaceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MarketPlaceService marketPlaceService;

    @InjectMocks
    private MarketPlaceController marketPlaceController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(marketPlaceController).build();
    }

    @Test
    void getApiDetailsById_returns200AndNoGatewaySecret() throws Exception {
        ApiDetailsDTO dto = new ApiDetailsDTO(
                1, "Egypt Weather API", "Forecasts", "HOSTED", "egypt-weather-api",
                "PUBLIC", null, LocalDateTime.now(), LocalDateTime.now(),
                new ApiDetailsDTO.SellerSummary(1, "Alice Johnson"),
                List.of("Weather"), List.of("Java"), List.of("Spring Boot"),
                List.of(new ApiDetailsDTO.EndpointItem(1, "GET", "/v1/forecast", null, null)),
                List.of(new ApiDetailsDTO.PlanItem(1, "Free", BigDecimal.ZERO, 1000, 10, 30)),
                List.of()
        );
        when(marketPlaceService.getApiDetailsById(1)).thenReturn(dto);

        mockMvc.perform(get("/api/marketplace/apis/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Egypt Weather API"))
                .andExpect(jsonPath("$.seller.name").value("Alice Johnson"))
                .andExpect(jsonPath("$.gatewaySecret").doesNotExist());
    }

    @Test
    void getApiDetailsById_returns404WhenNotFound() throws Exception {
        when(marketPlaceService.getApiDetailsById(999))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "API project not found"));

        mockMvc.perform(get("/api/marketplace/apis/999"))
                .andExpect(status().isNotFound());
    }
}