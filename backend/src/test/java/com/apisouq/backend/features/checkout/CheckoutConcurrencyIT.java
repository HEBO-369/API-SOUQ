package com.apisouq.backend.features.checkout;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.ParsedWebhookEvent;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.StripeCheckoutSessionResult;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.*;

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
class CheckoutConcurrencyIT {

    private static final int BUYER_CLEAN_ID = 9104;
    private static final int OCR_API_ID = 9101;
    private static final int ACTIVE_PLAN_ID = 9101;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserEntityRepository userEntityRepository;
    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @MockitoBean
    private StripeGateway stripeGateway;

    @Test
    void shouldAllowAtMostOneActiveSubscriptionUnderSimultaneousCheckouts() throws Exception {
        String bearer = bearerTokenFor(BUYER_CLEAN_ID);

        when(stripeGateway.createCheckoutSession(any())).thenReturn(
                new StripeCheckoutSessionResult("cs_test_race_1", "https://checkout.stripe.com/pay/cs_test_race_1"),
                new StripeCheckoutSessionResult("cs_test_race_2", "https://checkout.stripe.com/pay/cs_test_race_2")
        );
        when(stripeGateway.verifyAndParseWebhook("payload_1", "sig")).thenReturn(
                new ParsedWebhookEvent("evt_race_1", "checkout.session.completed", "cs_test_race_1", "pi_race_1", null, false)
        );
        when(stripeGateway.verifyAndParseWebhook("payload_2", "sig")).thenReturn(
                new ParsedWebhookEvent("evt_race_2", "checkout.session.completed", "cs_test_race_2", "pi_race_2", null, false)
        );

        List<Integer> checkoutStatuses = runAtSameTime(
                () -> postCheckout(bearer, ACTIVE_PLAN_ID),
                () -> postCheckout(bearer, ACTIVE_PLAN_ID)
        );
        assertThat(checkoutStatuses).containsExactly(201, 201);

        runAtSameTime(
                () -> postWebhook("payload_1"),
                () -> postWebhook("payload_2")
        );

        // only one subscription must end up ACTIVE in Postgres
        long activeCount = subscriptionRepository.countByBuyerIdAndApiProjectIdAndStatus(
                BUYER_CLEAN_ID, OCR_API_ID, SubscriptionStatus.ACTIVE);
        assertThat(activeCount).isEqualTo(1);
    }

    private String bearerTokenFor(int userId) {
        UserEntity user = userEntityRepository.findById(userId).orElseThrow();
        return "Bearer " + jwtService.generateToken(user);
    }

    private int postCheckout(String bearer, int planId) throws Exception {
        return mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"planId\": " + planId + "}"))
                .andReturn().getResponse().getStatus();
    }

    private int postWebhook(String payload) throws Exception {
        return mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Stripe-Signature", "sig")
                        .content(payload))
                .andReturn().getResponse().getStatus();
    }

    private List<Integer> runAtSameTime(Callable<Integer> task1, Callable<Integer> task2) throws Exception {
        CyclicBarrier startLine = new CyclicBarrier(2);

        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<Integer> first = pool.submit(() -> {
                startLine.await(5, TimeUnit.SECONDS);
                return task1.call();
            });
            Future<Integer> second = pool.submit(() -> {
                startLine.await(5, TimeUnit.SECONDS);
                return task2.call();
            });

            return List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
        }
    }
}