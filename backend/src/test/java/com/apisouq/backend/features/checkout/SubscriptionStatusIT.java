package com.apisouq.backend.features.checkout;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/checkout-test-data.sql")
class SubscriptionStatusIT {

    private static final int OWNER_BUYER_ID = 9103;
    private static final int OTHER_BUYER_ID = 9104;
    private static final int OWNER_SUBSCRIPTION_ID = 9101;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserEntityRepository userEntityRepository;

    @MockitoBean
    private StripeGateway stripeGateway;

    private String bearerTokenFor(int userId) {
        UserEntity user = userEntityRepository.findById(userId).orElseThrow();
        return "Bearer " + jwtService.generateToken(user);
    }

    @Test
    @Sql({"/sql/checkout-test-data.sql"})
    @Sql(statements = "UPDATE subscription_plans SET request_limit=5 WHERE id=9101")
    void shouldAllowOwnerToReadOwnSubscriptionStatus() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions/{id}", OWNER_SUBSCRIPTION_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(OWNER_BUYER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(OWNER_SUBSCRIPTION_ID))
                .andExpect(jsonPath("$.apiId").value(9101))
                .andExpect(jsonPath("$.planId").value(9101))
                .andExpect(jsonPath("$.requestLimit").value(10000))
                .andExpect(jsonPath("$.apiTitle").value("Checkout OCR API"))
                .andExpect(jsonPath("$.planName").value("Pro Monthly"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldRejectDifferentUserWith403Or404() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions/{id}", OWNER_SUBSCRIPTION_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(OTHER_BUYER_ID)))
                .andExpect(status().is(anyOf(is(403), is(404))));
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions/{id}", OWNER_SUBSCRIPTION_ID))
                .andExpect(status().is(anyOf(is(401), is(403))));
    }

    @Test
    void shouldReturn404WhenSubscriptionDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions/{id}", 999999)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(OWNER_BUYER_ID)))
                .andExpect(status().isNotFound());
    }
}