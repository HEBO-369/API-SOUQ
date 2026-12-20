package com.apisouq.backend.features.seller;

import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.ParsedWebhookEvent;
import com.apisouq.backend.features.checkout.repository.ProcessedWebhookEventRepository;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/stripe-connect-test-data.sql")
class StripeAccountWebhookIT {

    private static final String PENDING_ACCOUNT = "acct_test_pending_9201";
    private static final String ACTIVE_ACCOUNT = "acct_test_active_9202";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private SellerRepository sellerRepository;
    @Autowired
    private ProcessedWebhookEventRepository processedWebhookEventRepository;

    @MockitoBean
    private StripeGateway stripeGateway;

    private void deliver(String eventId, String accountId, boolean transfersActive) throws Exception {
        when(stripeGateway.verifyAndParseWebhook(anyString(), eq("t=1,v1=ok")))
                .thenReturn(new ParsedWebhookEvent(
                        eventId, "account.updated", null, null, accountId, transfersActive));

        mockMvc.perform(post("/api/v1/webhooks/stripe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Stripe-Signature", "t=1,v1=ok")
                        .content("{\"id\":\"" + eventId + "\",\"type\":\"account.updated\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldEnableTransfersWhenAccountBecomesActive() throws Exception {
        deliver("evt_acct_enable_9201", PENDING_ACCOUNT, true);

        SellerEntity seller = sellerRepository.findById(9201).orElseThrow();
        assertThat(seller.getTransfersEnabled()).isTrue();
        assertThat(seller.getStripeAccountId()).isEqualTo(PENDING_ACCOUNT);
        assertThat(processedWebhookEventRepository.existsById("evt_acct_enable_9201")).isTrue();
    }

    @Test
    void shouldDisableTransfersWhenAccountStopsBeingActive() throws Exception {
        deliver("evt_acct_disable_9202", ACTIVE_ACCOUNT, false);

        SellerEntity seller = sellerRepository.findById(9202).orElseThrow();
        assertThat(seller.getTransfersEnabled()).isFalse();
        assertThat(seller.getStripeAccountId()).isEqualTo(ACTIVE_ACCOUNT);
        assertThat(processedWebhookEventRepository.existsById("evt_acct_disable_9202")).isTrue();
    }

    @Test
    void shouldAcknowledgeUnknownAccountWithoutChangingAnything() throws Exception {
        deliver("evt_acct_unknown_1", "acct_not_in_our_db", true);

        assertThat(sellerRepository.findById(9201).orElseThrow().getTransfersEnabled()).isFalse();
        assertThat(sellerRepository.findById(9202).orElseThrow().getTransfersEnabled()).isTrue();
        assertThat(sellerRepository.findById(9203).orElseThrow().getStripeAccountId()).isNull();
        assertThat(processedWebhookEventRepository.existsById("evt_acct_unknown_1")).isTrue();
    }

    @Test
    void shouldAcknowledgeNullAccountIdWithoutChangingAnything() throws Exception {
        deliver("evt_acct_null_1", null, true);

        assertThat(sellerRepository.findById(9201).orElseThrow().getTransfersEnabled()).isFalse();
        assertThat(sellerRepository.findById(9203).orElseThrow().getTransfersEnabled()).isFalse();
        assertThat(processedWebhookEventRepository.existsById("evt_acct_null_1")).isTrue();
    }

    @Test
    void shouldTreatReplayedEventAsNoOp() throws Exception {
        deliver("evt_acct_replay_9201", PENDING_ACCOUNT, true);
        assertThat(sellerRepository.findById(9201).orElseThrow().getTransfersEnabled()).isTrue();

        SellerEntity seller = sellerRepository.findById(9201).orElseThrow();
        seller.setTransfersEnabled(false);
        sellerRepository.saveAndFlush(seller);

        deliver("evt_acct_replay_9201", PENDING_ACCOUNT, true);

        SellerEntity after = sellerRepository.findById(9201).orElseThrow();
        assertThat(after.getTransfersEnabled()).isFalse();
        assertThat(after.getStripeAccountId()).isEqualTo(PENDING_ACCOUNT);
    }
}
