package com.apisouq.backend.features.checkout.controller;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.checkout.dto.CheckoutPlanSummaryResponse;
import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionRequest;
import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionResponse;
import com.apisouq.backend.features.checkout.dto.SubscriptionStatusResponse;
import com.apisouq.backend.features.checkout.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateCheckoutSessionResponse createSession(
            @AuthenticationPrincipal UserEntity currentUser,
            @Valid @RequestBody CreateCheckoutSessionRequest request
    ) {
        return checkoutService.createCheckoutSession(currentUser.getId(), request.planId());
    }

    @GetMapping("/{id}")
    public SubscriptionStatusResponse getSubscriptionStatus(
            @AuthenticationPrincipal UserEntity currentUser,
            @PathVariable Integer id
    ) {
        return checkoutService.getSubscriptionStatus(currentUser.getId(), id);
    }

    @GetMapping("/checkout/plans/{planId}")
    public CheckoutPlanSummaryResponse getPlanSummary(@PathVariable Integer planId) {
        return checkoutService.getCheckoutPlanSummary(planId);
    }

}