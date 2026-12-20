package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.seller.dto.SellerStripeStatusResponse;
import com.apisouq.backend.features.seller.dto.StripeDashboardLinkResponse;
import com.apisouq.backend.features.seller.dto.StripeOnboardingResponse;
import com.apisouq.backend.features.seller.dto.StripePayoutStatus;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
public class SellerStripeService {

    private final SellerRepository sellerRepository;
    private final CurrentUserService currentUserService;
    private final StripeGateway stripeGateway;

    public SellerStripeStatusResponse getStatus() {
        SellerEntity seller = loadCurrentSeller();
        StripePayoutStatus status = deriveStatus(seller);

        if (status == StripePayoutStatus.PENDING && isTransfersActiveAtStripe(seller.getStripeAccountId())) {
            // Webhook may be late or missed: promote the seller now.
            seller.setTransfersEnabled(true);
            sellerRepository.save(seller);
            status = StripePayoutStatus.ACTIVE;
        }

        return toResponse(status);
    }

    public StripeOnboardingResponse onboard() {
        SellerEntity seller = loadCurrentSeller();
        if (deriveStatus(seller) == StripePayoutStatus.ACTIVE) {
            throw new IllegalStateException("Stripe payouts are already active.");
        }

        String accountId = seller.getStripeAccountId();
        if (isBlank(accountId)) {
            String contactEmail = currentUserService.getCurrentUser().getEmail();
            accountId = stripeGateway.createExpressAccount(seller.getUserId(), contactEmail);
            // Persist before creating the link: a failed link call or abandoned flow must not orphan the account.
            seller.setStripeAccountId(accountId);
            sellerRepository.save(seller);
        }

        return new StripeOnboardingResponse(stripeGateway.createAccountLink(accountId));
    }

    public StripeDashboardLinkResponse createDashboardLink() {
        SellerEntity seller = loadCurrentSeller();
        if (deriveStatus(seller) != StripePayoutStatus.ACTIVE) {
            throw new IllegalStateException("Stripe payouts are not active yet.");
        }
        return new StripeDashboardLinkResponse(stripeGateway.createLoginLink(seller.getStripeAccountId()));
    }

    public void syncTransfersEnabled(String stripeAccountId, boolean transfersActive) {
        if (isBlank(stripeAccountId)) {
            log.info("Ignoring account.updated without a Stripe account id");
            return;
        }

        Optional<SellerEntity> found = sellerRepository.findByStripeAccountId(stripeAccountId);
        if (found.isEmpty()) {
            log.info("Ignoring account.updated for unknown Stripe account {}", stripeAccountId);
            return;
        }

        SellerEntity seller = found.get();
        if (Boolean.TRUE.equals(seller.getTransfersEnabled()) == transfersActive) {
            return;
        }
        seller.setTransfersEnabled(transfersActive);
        sellerRepository.save(seller);
        log.info("Seller {} transfers_enabled set to {}", seller.getUserId(), transfersActive);
    }

    public static StripePayoutStatus deriveStatus(SellerEntity seller) {
        if (isBlank(seller.getStripeAccountId())) {
            return StripePayoutStatus.NOT_CONNECTED;
        }
        return Boolean.TRUE.equals(seller.getTransfersEnabled())
                ? StripePayoutStatus.ACTIVE
                : StripePayoutStatus.PENDING;
    }

    private SellerEntity loadCurrentSeller() {
        Integer sellerId = currentUserService.getCurrentSellerId();
        return sellerRepository.findById(sellerId)
                .orElseThrow(() -> new AccessDeniedException("Seller profile was not found."));
    }

    private boolean isTransfersActiveAtStripe(String accountId) {
        try {
            return stripeGateway.isTransfersActive(accountId);
        } catch (Exception e) {
            log.warn("Could not sync Stripe account {}: {}", accountId, e.getMessage());
            return false;
        }
    }

    private static SellerStripeStatusResponse toResponse(StripePayoutStatus status) {
        return new SellerStripeStatusResponse(
                status.name(),
                status != StripePayoutStatus.NOT_CONNECTED,
                status == StripePayoutStatus.ACTIVE
        );
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
