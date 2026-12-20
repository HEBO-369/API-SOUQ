package com.apisouq.backend.features.checkout.controller;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.checkout.dto.ApiKeyRetrievalResponse;
import com.apisouq.backend.features.checkout.dto.CheckoutPlanSummaryResponse;
import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionRequest;
import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionResponse;
import com.apisouq.backend.features.checkout.dto.SubscriptionStatusResponse;
import com.apisouq.backend.features.checkout.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")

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

    @GetMapping
    public List<SubscriptionStatusResponse> getMySubscriptions(
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return checkoutService.getBuyerSubscriptions(currentUser.getId());
    }

    @GetMapping("/{id}")
    public SubscriptionStatusResponse getSubscriptionStatus(
            @AuthenticationPrincipal UserEntity currentUser,
            @PathVariable Integer id
    ) {
        return checkoutService.getSubscriptionStatus(currentUser.getId(), id);
    }

    @PostMapping("/{subscriptionId}/api-key/retrieve")
    public ResponseEntity<ApiKeyRetrievalResponse> retrieveApiKey(
            @AuthenticationPrincipal UserEntity currentUser,
            @PathVariable Integer subscriptionId
    ) {
        ApiKeyRetrievalResponse response = checkoutService.retrieveOneTimeApiKey(currentUser.getId(), subscriptionId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    @PostMapping("/{id}/key/rotate")
    public ResponseEntity<ApiKeyRetrievalResponse> rotateApiKey(
            @AuthenticationPrincipal UserEntity currentUser,
            @PathVariable Integer id
    ) {
        ApiKeyRetrievalResponse response = checkoutService.rotateSubscriptionApiKey(currentUser.getId(), id);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    @GetMapping("/checkout/plans/{planId}")
    public CheckoutPlanSummaryResponse getPlanSummary(@PathVariable Integer planId) {
        return checkoutService.getCheckoutPlanSummary(planId);
    }

}