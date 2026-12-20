package com.apisouq.backend.features.buyer.controller;

import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.buyer.service.BuyerSubscriptionService;
import com.apisouq.backend.features.checkout.dto.SubscriptionDetailsDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/buyer/subscriptions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class BuyerSubscriptionController {

    private final BuyerSubscriptionService buyerSubscriptionService;
   private  final CurrentUserService currentUserService;
    @GetMapping("/{subscriptionId}")
    public ResponseEntity<SubscriptionDetailsDTO> getSubscriptionDetails(
            @PathVariable Integer subscriptionId

    ) {
Integer buyerId =currentUserService.getCurrentBuyerId();
System.out.println(buyerId);
        return ResponseEntity.ok(
                buyerSubscriptionService.getSubscriptionDetails(
                        subscriptionId,
                        buyerId
                )
        );
    }
}