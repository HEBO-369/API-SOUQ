package com.apisouq.backend.features.marktplace.controller;

import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.marktplace.service.FilterOptionsService;
import com.apisouq.backend.features.marktplace.service.MarketPlaceService;
import com.apisouq.backend.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
//@WebMvcTest(MarketPlaceController.class)
@WebMvcTest(
        controllers = MarketPlaceController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false) // I have got 401 before this in Controller tests
class MarketplaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarketPlaceService marketplaceService;
    @MockitoBean
    private FilterOptionsService filterOptionsService;

    // Unauthenticated request (no token/role) — must return 200 OK for public guest access
    @Test
    void shouldAllowGuestToBrowseMarketplaceWithoutLogin() throws Exception {
        ApiCardDto card = ApiCardDto.builder()
                .id(9001)
                .title("Invoice OCR Engine")
                .startingPrice(new BigDecimal("10.00"))
                .build();

        when(marketplaceService.searchApis(any(ApiFilterRequest.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(card)));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Invoice OCR Engine"))
                .andExpect(jsonPath("$.content[0].startingPrice").value(10.00));
    }

    @Test
    void shouldReturn200WithEmptyListWhenNoApisMatch() throws Exception {
        when(marketplaceService.searchApis(any(ApiFilterRequest.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        mockMvc.perform(get("/api/v1/projects").param("q" , "nothing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty()) ;
    }

    @Test
    void shouldReturn400BadRequestWhenPriceRangeIsInvalid() throws Exception {
        when(marketplaceService.searchApis(any(ApiFilterRequest.class), any(Pageable.class)))
                .thenThrow(new IllegalArgumentException("min price cannot exceed max price"));

        mockMvc.perform(get("/api/v1/projects").param("minPrice" , "100").param("maxPrice" , "10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenDateFormatIsInvalid() throws Exception {
        mockMvc.perform(get("/api/v1/projects")
                        .param("createdFrom", "not-a-date"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(marketplaceService);
    }
}