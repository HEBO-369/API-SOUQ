package com.apisouq.backend.features.marktplace.controller;

import com.apisouq.backend.common.exception.ApiProjectNotFoundException;
import com.apisouq.backend.features.marktplace.dto.ApiDetailsDto;
import com.apisouq.backend.features.marktplace.service.FilterOptionsService;
import com.apisouq.backend.features.marktplace.service.MarketPlaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MarketPlaceControllerDetailsTest {

    @Mock private MarketPlaceService marketPlaceService;
    @Mock private FilterOptionsService filterOptionsService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new MarketPlaceController(marketPlaceService, filterOptionsService)
        ).build();
    }

    private static ApiDetailsDto sampleDto() {
        return new ApiDetailsDto(
                1, "Weather Forecast API", "weather-forecast-api", "Desc", "HOSTED", "ACTIVE",
                null, BigDecimal.ZERO, null, null, null,
                List.of("Weather"), List.of("Python"), List.of("FastAPI"),
                null, List.of(), List.of(), List.of()
        );
    }

    @Test
    void getProjectById_returns200AndDoesNotExposeSensitiveFields() throws Exception {
        when(marketPlaceService.getApiDetailsById(1)).thenReturn(sampleDto());

        mockMvc.perform(get("/api/v1/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Weather Forecast API"))
                .andExpect(content().string(not(containsString("gatewaySecret"))))
                .andExpect(content().string(not(containsString("externalBaseUrl"))));
    }

    @Test
    void getProjectBySlug_returns200() throws Exception {
        when(marketPlaceService.getApiDetailsBySlug("weather-forecast-api")).thenReturn(sampleDto());

        mockMvc.perform(get("/api/v1/projects/slug/weather-forecast-api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("weather-forecast-api"));
    }

    @Test
    void getProjectById_returns404WhenNotFound() throws Exception {
        when(marketPlaceService.getApiDetailsById(999))
                .thenThrow(new ApiProjectNotFoundException("API project not found with id: 999"));

        mockMvc.perform(get("/api/v1/projects/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
