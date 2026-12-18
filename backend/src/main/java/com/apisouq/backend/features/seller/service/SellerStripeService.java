package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.seller.dto.SellerStripeStatusResponse;
import com.apisouq.backend.features.seller.dto.StripeDashboardLinkResponse;
import com.apisouq.backend.features.seller.dto.StripeOnboardingResponse;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SellerStripeService {

    private final SellerRepository sellerRepository;
    private final CurrentUserService currentUserService;
    private final StripeGateway stripeGateway;

    public SellerStripeStatusResponse getStatus() {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }

    public StripeOnboardingResponse onboard() {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }

    public StripeDashboardLinkResponse createDashboardLink() {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }

    public void syncTransfersEnabled(String stripeAccountId, boolean transfersActive) {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }
}
