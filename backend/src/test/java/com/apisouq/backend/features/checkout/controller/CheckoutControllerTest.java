package com.apisouq.backend.features.checkout.controller;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionResponse;
import com.apisouq.backend.features.checkout.service.CheckoutService;
import com.apisouq.backend.security.JwtFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = CheckoutController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class CheckoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CheckoutService checkoutService;

    @BeforeEach
    void setUpPrincipal() {
        UserEntity buyer = new UserEntity();
        buyer.setId(9104);
        var auth = new UsernamePasswordAuthenticationToken(buyer, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturn201WithCheckoutUrlWhenRequestIsValid() throws Exception {
        when(checkoutService.createCheckoutSession(9104, 9101))
                .thenReturn(new CreateCheckoutSessionResponse(501, "https://checkout.stripe.com/c/pay/cs_test_1"));

        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 9101}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subscriptionId").value(501))
                .andExpect(jsonPath("$.checkoutUrl").value("https://checkout.stripe.com/c/pay/cs_test_1"));
    }

    @Test
    void shouldReturn400WhenPlanIdIsMissing() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(checkoutService);
    }
}