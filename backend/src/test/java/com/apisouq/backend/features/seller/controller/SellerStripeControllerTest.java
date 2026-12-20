package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.SellerStripeStatusResponse;
import com.apisouq.backend.features.seller.dto.StripeDashboardLinkResponse;
import com.apisouq.backend.features.seller.dto.StripeOnboardingResponse;
import com.apisouq.backend.features.seller.service.SellerStripeService;
import com.apisouq.backend.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = SellerStripeController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class SellerStripeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SellerStripeService sellerStripeService;

    @Test
    void shouldReturnOnboardingUrl() throws Exception {
        when(sellerStripeService.onboard())
                .thenReturn(new StripeOnboardingResponse("https://connect.stripe.com/setup/abc"));

        mockMvc.perform(post("/api/v1/seller/stripe/onboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.onboardingUrl").value("https://connect.stripe.com/setup/abc"));
    }

    @Test
    void shouldReturnStatus() throws Exception {
        when(sellerStripeService.getStatus())
                .thenReturn(new SellerStripeStatusResponse("PENDING", true, false));

        mockMvc.perform(get("/api/v1/seller/stripe/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.connected").value(true))
                .andExpect(jsonPath("$.transfersEnabled").value(false));
    }

    @Test
    void shouldReturnDashboardLink() throws Exception {
        when(sellerStripeService.createDashboardLink())
                .thenReturn(new StripeDashboardLinkResponse("https://connect.stripe.com/express/abc"));

        mockMvc.perform(post("/api/v1/seller/stripe/dashboard-link"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://connect.stripe.com/express/abc"));
    }

    @Test
    void shouldReturn409WhenServiceThrowsIllegalState() throws Exception {
        when(sellerStripeService.onboard())
                .thenThrow(new IllegalStateException("Stripe payouts are already active."));

        mockMvc.perform(post("/api/v1/seller/stripe/onboard"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Stripe payouts are already active."));
    }

    @Test
    void shouldReturn409ForDashboardLinkWhenNotActive() throws Exception {
        when(sellerStripeService.createDashboardLink())
                .thenThrow(new IllegalStateException("Stripe payouts are not active yet."));

        mockMvc.perform(post("/api/v1/seller/stripe/dashboard-link"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Stripe payouts are not active yet."));
    }

    @Test
    void shouldReturn403WhenUserHasNoSellerProfile() throws Exception {
        when(sellerStripeService.getStatus())
                .thenThrow(new AccessDeniedException("Seller profile was not found."));

        mockMvc.perform(get("/api/v1/seller/stripe/status"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Seller profile was not found."));
    }
}
