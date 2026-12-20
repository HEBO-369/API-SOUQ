package com.apisouq.backend.features.checkout;

import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.entity.PaymentTransactionEntity;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.ParsedWebhookEvent;
import com.apisouq.backend.features.checkout.repository.PaymentTransactionRepository;
import com.apisouq.backend.features.checkout.repository.ProcessedWebhookEventRepository;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/checkout-test-data.sql")
class StripeWebhookIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;
    @Autowired
    private ProcessedWebhookEventRepository processedWebhookEventRepository;

    @MockitoBean
    private StripeGateway stripeGateway;

    @Test
    @Sql({"/sql/checkout-test-data.sql"})
    @Sql(statements = "UPDATE subscription_plans SET price=25, duration_days=7, is_active=false WHERE id=9101")
    void shouldActivatePendingSubscriptionAndRecordPaymentWhenSignatureIsValid() throws Exception {
        String rawPayload = """
                {"id":"evt_complete_9102","type":"checkout.session.completed"}
                """;

        when(stripeGateway.verifyAndParseWebhook(rawPayload, "t=1,v1=ok"))
                .thenReturn(new ParsedWebhookEvent(
                        "evt_complete_9102",
                        "checkout.session.completed",
                        "cs_test_pending_9102",
                        "pi_test_9102",
                        null,
                        false
                ));

        mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Stripe-Signature", "t=1,v1=ok")
                        .content(rawPayload))
                .andExpect(status().isOk());

        SubscriptionEntity sub = subscriptionRepository.findById(9102).orElseThrow();
        assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(sub.getStartDate()).isNotNull();
        assertThat(sub.getEndDate()).isNotNull();
        assertThat(ChronoUnit.DAYS.between(sub.getStartDate(), sub.getEndDate())).isEqualTo(30);

        PaymentTransactionEntity tx = paymentTransactionRepository
                .findByExternalReference("pi_test_9102")
                .orElseThrow();
        assertThat(tx.getAmount()).isEqualByComparingTo("100.00");
        assertThat(tx.getPlatformFee()).isEqualByComparingTo("10.00");
        assertThat(tx.getSellerAmount()).isEqualByComparingTo("90.00");
        assertThat(tx.getStatus()).isEqualTo("COMPLETED");
        assertThat(processedWebhookEventRepository.existsById("evt_complete_9102")).isTrue();
    }

    @Test
    void shouldReturn400AndLeaveDatabaseUnchangedWhenSignatureIsInvalid() throws Exception {
        when(stripeGateway.verifyAndParseWebhook(any(), eq("bad_sig")))
                .thenThrow(new IllegalArgumentException("Invalid Stripe webhook signature"));

        mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Stripe-Signature", "bad_sig")
                        .content("{}"))
                .andExpect(status().isBadRequest());

        SubscriptionEntity sub = subscriptionRepository.findById(9102).orElseThrow();
        assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.PENDING);
    }

    @Test
    void shouldIgnoreDuplicateEventIdAndReturn200() throws Exception {
        String rawPayload = """
                {"id":"evt_complete_dup_9102","type":"checkout.session.completed"}
                """;

        when(stripeGateway.verifyAndParseWebhook(rawPayload, "t=1,v1=ok"))
                .thenReturn(new ParsedWebhookEvent(
                        "evt_complete_dup_9102",
                        "checkout.session.completed",
                        "cs_test_pending_9102",
                        "pi_test_dup_9102",
                        null,
                        false
                ));

        mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Stripe-Signature", "t=1,v1=ok")
                        .content(rawPayload))
                .andExpect(status().isOk());

        // Second delivery of same Stripe
        mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Stripe-Signature", "t=1,v1=ok")
                        .content(rawPayload))
                .andExpect(status().isOk());

        assertThat(processedWebhookEventRepository.existsById("evt_complete_dup_9102")).isTrue();
        assertThat(paymentTransactionRepository.findByExternalReference("pi_test_dup_9102")).isPresent();
    }

    // Return 200 for unknown sessions so stripe stops retrying an unrecoverable event
    @Test
    void shouldAcknowledgeUnknownSessionWithoutModifyingDatabase() throws Exception {
        String rawPayload = """
                {"id":"evt_unknown_999","type":"checkout.session.completed"}
                """;

        when(stripeGateway.verifyAndParseWebhook(rawPayload, "t=1,v1=ok"))
                .thenReturn(new ParsedWebhookEvent(
                        "evt_unknown_999",
                        "checkout.session.completed",
                        "cs_test_does_not_exist",
                        "pi_test_unknown_999",
                        null,
                        false
                ));

        mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Stripe-Signature", "t=1,v1=ok")
                        .content(rawPayload))
                .andExpect(status().isOk());

        assertThat(paymentTransactionRepository.findByExternalReference("pi_test_unknown_999")).isEmpty();
        assertThat(subscriptionRepository.findById(9102).orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.PENDING);
    }
}