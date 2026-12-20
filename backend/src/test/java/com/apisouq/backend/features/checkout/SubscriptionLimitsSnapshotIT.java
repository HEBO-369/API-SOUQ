package com.apisouq.backend.features.checkout;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.StripeCheckoutSessionResult;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = {"/sql/checkout-test-cleanup.sql", "/sql/checkout-test-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/checkout-test-cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class SubscriptionLimitsSnapshotIT {

    private static final int BUYER_ID = 9104;
    private static final int PLAN_ID = 9101;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserEntityRepository userEntityRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private StripeGateway stripeGateway;

    private void checkout() throws Exception {
        UserEntity user = userEntityRepository.findById(BUYER_ID).orElseThrow();
        when(stripeGateway.createCheckoutSession(any())).thenReturn(
                new StripeCheckoutSessionResult("cs_test_limits_1", "https://checkout.stripe.com/pay/cs_test_limits_1"));

        int status = mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"planId\": " + PLAN_ID + "}"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isEqualTo(201);
    }

    private Map<String, Object> pendingSubscription() {
        return jdbcTemplate.queryForMap(
                "SELECT request_limit, rate_limit_per_minute, purchased_price, duration_days FROM subscriptions WHERE buyer_id = ? AND status = 'PENDING'",
                BUYER_ID);
    }

    @Test
    void createCheckoutSession_newSubscription_getsThePlanLimits() throws Exception {
        checkout();

        Map<String, Object> row = pendingSubscription();

        assertThat(row.get("request_limit")).isEqualTo(10000);
        assertThat(row.get("rate_limit_per_minute")).isEqualTo(60);
        assertThat(row.get("duration_days")).isEqualTo(30);
        assertThat(row.get("purchased_price")).isEqualTo(new java.math.BigDecimal("100.00"));
    }

    @Test
    void planEditedLater_existingSubscriptionKeepsItsSnapshot() throws Exception {
        checkout();

        jdbcTemplate.update("UPDATE subscription_plans SET price = 6, duration_days = 2, request_limit = 1, rate_limit_per_minute = 1 WHERE id = ?", PLAN_ID);

        Map<String, Object> row = pendingSubscription();
        assertThat(row.get("request_limit")).isEqualTo(10000);
        assertThat(row.get("rate_limit_per_minute")).isEqualTo(60);
        assertThat(row.get("duration_days")).isEqualTo(30);
        assertThat(row.get("purchased_price")).isEqualTo(new java.math.BigDecimal("100.00"));
    }

    @Test
    void createCheckoutSession_unlimitedPlan_subscriptionLimitsStayNull() throws Exception {
        jdbcTemplate.update("UPDATE subscription_plans SET request_limit = NULL, rate_limit_per_minute = NULL WHERE id = ?", PLAN_ID);

        checkout();

        Map<String, Object> row = pendingSubscription();
        assertThat(row.get("request_limit")).isNull();
        assertThat(row.get("rate_limit_per_minute")).isNull();
        assertThat(row.get("duration_days")).isEqualTo(30);
        assertThat(row.get("purchased_price")).isEqualTo(new java.math.BigDecimal("100.00"));
    }
}
