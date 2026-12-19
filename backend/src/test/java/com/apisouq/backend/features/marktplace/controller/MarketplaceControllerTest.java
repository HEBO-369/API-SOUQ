package com.apisouq.backend.features.marktplace.controller;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.marktplace.service.FilterOptionsService;
import com.apisouq.backend.features.marktplace.service.MarketPlaceService;
import com.apisouq.backend.security.JwtService;
import com.apisouq.backend.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MarketPlaceController.class)
@Import(SecurityConfig.class)
class MarketplaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarketPlaceService marketplaceService;

    @MockitoBean
    private FilterOptionsService filterOptionsService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserEntityRepository userEntityRepository;

    private UserEntity buildUser(int id) {
        return UserEntity.builder()
                .id(id)
                .email("dev@apisouq.com")
                .password("encoded")
                .build();
    }

    @Test
    void getMyProjects_withoutAuth_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/projects/mine"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getSubscribedProjects_withoutAuth_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/projects/subscribed"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getMyProjects_authenticated_passesUserIdAndQueryParams() throws Exception {
        UserEntity currentUser = buildUser(42);
        ApiCardDto card = ApiCardDto.builder()
                .id(7)
                .title("Payments API")
                .slug("payments-api")
                .build();

        when(marketplaceService.getMyProjects(eq(42), any(ApiFilterRequest.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(card), PageRequest.of(0, 12), 1));

        mockMvc.perform(get("/api/v1/projects/mine")
                        .with(user(currentUser))
                        .param("q", "pay")
                        .param("page", "0")
                        .param("size", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(7))
                .andExpect(jsonPath("$.content[0].title").value("Payments API"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        ArgumentCaptor<ApiFilterRequest> filterCaptor = ArgumentCaptor.forClass(ApiFilterRequest.class);
        verify(marketplaceService).getMyProjects(eq(42), filterCaptor.capture(), any(Pageable.class));
        assertThat(filterCaptor.getValue().getQ()).isEqualTo("pay");
    }

    @Test
    void getSubscribedProjects_authenticated_returnsPageForCurrentUser() throws Exception {
        UserEntity currentUser = buildUser(99);
        ApiCardDto card = ApiCardDto.builder()
                .id(15)
                .title("Maps Routing API")
                .slug("maps-routing")
                .build();

        when(marketplaceService.getSubscribedProjects(eq(99), any(ApiFilterRequest.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(card), PageRequest.of(0, 12), 1));

        mockMvc.perform(get("/api/v1/projects/subscribed")
                        .with(user(currentUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(15))
                .andExpect(jsonPath("$.content[0].title").value("Maps Routing API"));
    }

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
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void shouldReturn400BadRequestWhenPriceRangeIsInvalid() throws Exception {
        when(marketplaceService.searchApis(any(ApiFilterRequest.class), any(Pageable.class)))
                .thenThrow(new IllegalArgumentException("min price cannot exceed max price"));

        mockMvc.perform(get("/api/v1/projects").param("minPrice", "100").param("maxPrice", "10"))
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