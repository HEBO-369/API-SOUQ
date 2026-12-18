package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.SellerStripeStatusResponse;
import com.apisouq.backend.features.seller.service.SellerStripeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SellerStripeSecurityIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SellerStripeService sellerStripeService;

    @Test
    void shouldRejectUnauthenticatedStatusRequest() throws Exception {
        int code = mockMvc.perform(get("/api/v1/seller/stripe/status"))
                .andReturn().getResponse().getStatus();

        assertThat(code).isIn(401, 403);
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldAllowAuthenticatedUserRole() throws Exception {
        when(sellerStripeService.getStatus())
                .thenReturn(new SellerStripeStatusResponse("NOT_CONNECTED", false, false));

        mockMvc.perform(get("/api/v1/seller/stripe/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NOT_CONNECTED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldForbidNonUserRoleViaPreAuthorize() throws Exception {
        mockMvc.perform(get("/api/v1/seller/stripe/status"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldKeepStripeWebhookReachableWithoutJwt() throws Exception {
        mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
