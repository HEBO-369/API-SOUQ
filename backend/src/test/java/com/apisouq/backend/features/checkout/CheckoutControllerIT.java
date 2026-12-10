package com.apisouq.backend.features.checkout;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.StripeCheckoutSessionCommand;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.StripeCheckoutSessionResult;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/checkout-test-data.sql")
class CheckoutControllerIT {

    private static final int SELLER_READY_USER_ID = 9101;
    private static final int BUYER_ACTIVE_ID = 9103;
    private static final int BUYER_CLEAN_ID = 9104;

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

    private String bearerTokenFor(int userId) {
        UserEntity user = userEntityRepository.findById(userId).orElseThrow();
        return "Bearer " + jwtService.generateToken(user);
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 9101}
                                """))
                .andExpect(status().is(anyOf(is(401), is(403))));

        verifyNoInteractions(stripeGateway);
    }

    @Test
    void shouldCreatePendingSubscriptionAndSendExactFeeSplitToStripe() throws Exception {
        when(stripeGateway.createCheckoutSession(any()))
                .thenReturn(new StripeCheckoutSessionResult(
                        "cs_test_new_500",
                        "https://checkout.stripe.com/pay/cs_test_new_500"
                ));

        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_CLEAN_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 9101}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.checkoutUrl").value("https://checkout.stripe.com/pay/cs_test_new_500"));

        ArgumentCaptor<StripeCheckoutSessionCommand> captor =
                ArgumentCaptor.forClass(StripeCheckoutSessionCommand.class);
        verify(stripeGateway).createCheckoutSession(captor.capture());

        StripeCheckoutSessionCommand cmd = captor.getValue();
        assertThat(cmd.amountCents()).isEqualTo(10_000L);
        assertThat(cmd.applicationFeeCents()).isEqualTo(1_000L);
        assertThat(cmd.sellerStripeAccountId()).isEqualTo("acct_test_ready_9101");

        SubscriptionEntity saved = subscriptionRepository
                .findByStripeCheckoutSessionId("cs_test_new_500")
                .orElseThrow();
        assertThat(saved.getBuyerId()).isEqualTo(BUYER_CLEAN_ID);
        assertThat(saved.getStatus()).isEqualTo(SubscriptionStatus.PENDING);
        assertThat(saved.getId()).isEqualTo(cmd.subscriptionId());
    }

    @Test
    void shouldReturn409WhenBuyerAlreadyHasActiveSubscriptionOnApi() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_ACTIVE_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 9101}
                                """))
                .andExpect(status().isConflict());

        verifyNoInteractions(stripeGateway);
    }

    @Test
    void shouldReturn400WhenPlanIsInactive() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_CLEAN_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 9102}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stripeGateway);
    }

    @Test
    void shouldReturn400WhenSellerBuysOwnApi() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(SELLER_READY_USER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 9101}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stripeGateway);
    }

    @Test
    void shouldReturn400WhenSellerTransfersNotEnabled() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_CLEAN_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 9103}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stripeGateway);
    }

    @Test
    void shouldReturn404WhenPlanDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/v1/subscriptions/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_CLEAN_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planId": 999999}
                                """))
                .andExpect(status().isNotFound());

        verifyNoInteractions(stripeGateway);
    }
}