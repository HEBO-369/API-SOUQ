package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.SellerStripeStatusResponse;
import com.apisouq.backend.features.seller.dto.StripeDashboardLinkResponse;
import com.apisouq.backend.features.seller.dto.StripeOnboardingResponse;
import com.apisouq.backend.features.seller.service.SellerStripeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/seller/stripe")
@RequiredArgsConstructor
public class SellerStripeController {

    private final SellerStripeService sellerStripeService;

    @PostMapping("/onboard")
    @PreAuthorize("hasRole('USER')")
    public StripeOnboardingResponse onboard() {
        return sellerStripeService.onboard();
    }

    @GetMapping("/status")
    @PreAuthorize("hasRole('USER')")
    public SellerStripeStatusResponse status() {
        return sellerStripeService.getStatus();
    }

    @PostMapping("/dashboard-link")
    @PreAuthorize("hasRole('USER')")
    public StripeDashboardLinkResponse dashboardLink() {
        return sellerStripeService.createDashboardLink();
    }
}
