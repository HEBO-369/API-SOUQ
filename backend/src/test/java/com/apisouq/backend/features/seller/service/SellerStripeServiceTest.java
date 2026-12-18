package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.seller.dto.SellerStripeStatusResponse;
import com.apisouq.backend.features.seller.dto.StripeDashboardLinkResponse;
import com.apisouq.backend.features.seller.dto.StripeOnboardingResponse;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SellerStripeServiceTest {

    private static final int SELLER_ID = 7;
    private static final String SELLER_EMAIL = "seller@test.local";

    @Mock
    private SellerRepository sellerRepository;
    @Mock
    private CurrentUserService currentUserService;
    @Mock
    private StripeGateway stripeGateway;

    private SellerStripeService service;

    @BeforeEach
    void setUp() {
        service = new SellerStripeService(sellerRepository, currentUserService, stripeGateway);
    }

    private SellerEntity seller(String accountId, boolean transfersEnabled) {
        return SellerEntity.builder()
                .userId(SELLER_ID)
                .stripeAccountId(accountId)
                .transfersEnabled(transfersEnabled)
                .build();
    }

    private void currentSellerIs(SellerEntity seller) {
        when(currentUserService.getCurrentSellerId()).thenReturn(SELLER_ID);
        when(sellerRepository.findById(SELLER_ID)).thenReturn(Optional.of(seller));
    }

    private void currentUserEmailIs(String email) {
        UserEntity user = mock(UserEntity.class);
        when(user.getEmail()).thenReturn(email);
        when(currentUserService.getCurrentUser()).thenReturn(user);
    }

    @Nested
    class Status {

        @Test
        void shouldReportNotConnectedWhenNoAccountId() {
            currentSellerIs(seller(null, false));

            SellerStripeStatusResponse res = service.getStatus();

            assertThat(res.status()).isEqualTo("NOT_CONNECTED");
            assertThat(res.connected()).isFalse();
            assertThat(res.transfersEnabled()).isFalse();
            verifyNoInteractions(stripeGateway);
        }

        @Test
        void shouldReportActiveWithoutCallingStripe() {
            currentSellerIs(seller("acct_1", true));

            SellerStripeStatusResponse res = service.getStatus();

            assertThat(res.status()).isEqualTo("ACTIVE");
            assertThat(res.connected()).isTrue();
            assertThat(res.transfersEnabled()).isTrue();
            verifyNoInteractions(stripeGateway);
        }

        @Test
        void shouldPromotePendingSellerWhenStripeReportsTransfersActive() {
            SellerEntity pending = seller("acct_1", false);
            currentSellerIs(pending);
            when(stripeGateway.isTransfersActive("acct_1")).thenReturn(true);

            SellerStripeStatusResponse res = service.getStatus();

            assertThat(pending.getTransfersEnabled()).isTrue();
            verify(sellerRepository).save(pending);
            assertThat(res.status()).isEqualTo("ACTIVE");
        }

        @Test
        void shouldStayPendingWhenStripeFails() {
            currentSellerIs(seller("acct_1", false));
            when(stripeGateway.isTransfersActive("acct_1")).thenThrow(new RuntimeException("stripe down"));

            SellerStripeStatusResponse res = service.getStatus();

            assertThat(res.status()).isEqualTo("PENDING");
            assertThat(res.transfersEnabled()).isFalse();
            verify(sellerRepository, never()).save(any());
        }
    }

    @Nested
    class Onboard {

        @Test
        void shouldCreateAndSaveAccountBeforeCreatingLink() {
            SellerEntity seller = seller(null, false);
            currentSellerIs(seller);
            currentUserEmailIs(SELLER_EMAIL);
            when(stripeGateway.createExpressAccount(SELLER_ID, SELLER_EMAIL)).thenReturn("acct_new");
            when(stripeGateway.createAccountLink("acct_new")).thenReturn("https://connect.stripe.com/setup/abc");

            StripeOnboardingResponse res = service.onboard();

            assertThat(res.onboardingUrl()).isEqualTo("https://connect.stripe.com/setup/abc");
            assertThat(seller.getStripeAccountId()).isEqualTo("acct_new");

            InOrder order = inOrder(stripeGateway, sellerRepository);
            order.verify(stripeGateway).createExpressAccount(SELLER_ID, SELLER_EMAIL);
            order.verify(sellerRepository).save(seller);
            order.verify(stripeGateway).createAccountLink("acct_new");
        }

        @Test
        void shouldReuseExistingAccountForPendingSeller() {
            currentSellerIs(seller("acct_existing", false));
            when(stripeGateway.createAccountLink("acct_existing")).thenReturn("https://connect.stripe.com/setup/retry");

            StripeOnboardingResponse res = service.onboard();

            assertThat(res.onboardingUrl()).isEqualTo("https://connect.stripe.com/setup/retry");
            verify(stripeGateway, never()).createExpressAccount(any(), any());
            verify(stripeGateway).createAccountLink("acct_existing");
        }

        @Test
        void shouldRejectWhenAlreadyActive() {
            currentSellerIs(seller("acct_1", true));

            assertThatThrownBy(() -> service.onboard()).isInstanceOf(IllegalStateException.class);
            verifyNoInteractions(stripeGateway);
        }
    }

    @Nested
    class DashboardLink {

        @Test
        void shouldReturnLoginLinkForActiveSeller() {
            currentSellerIs(seller("acct_1", true));
            when(stripeGateway.createLoginLink("acct_1")).thenReturn("https://connect.stripe.com/express/abc");

            StripeDashboardLinkResponse res = service.createDashboardLink();

            assertThat(res.url()).isEqualTo("https://connect.stripe.com/express/abc");
        }

        @Test
        void shouldRejectWhenNotActive() {
            currentSellerIs(seller("acct_1", false));

            assertThatThrownBy(() -> service.createDashboardLink()).isInstanceOf(IllegalStateException.class);
            verifyNoInteractions(stripeGateway);
        }
    }

    @Nested
    class SyncTransfersEnabled {

        @Test
        void shouldEnableTransfersWhenStripeReportsActive() {
            SellerEntity seller = seller("acct_1", false);
            when(sellerRepository.findByStripeAccountId("acct_1")).thenReturn(Optional.of(seller));

            service.syncTransfersEnabled("acct_1", true);

            assertThat(seller.getTransfersEnabled()).isTrue();
            verify(sellerRepository).save(seller);
        }

        @Test
        void shouldDisableTransfersWhenStripeReportsInactive() {
            SellerEntity seller = seller("acct_1", true);
            when(sellerRepository.findByStripeAccountId("acct_1")).thenReturn(Optional.of(seller));

            service.syncTransfersEnabled("acct_1", false);

            assertThat(seller.getTransfersEnabled()).isFalse();
            verify(sellerRepository).save(seller);
        }

        @Test
        void shouldIgnoreUnknownAccountId() {
            when(sellerRepository.findByStripeAccountId("acct_unknown")).thenReturn(Optional.empty());

            service.syncTransfersEnabled("acct_unknown", true);

            verify(sellerRepository, never()).save(any());
        }
    }
}