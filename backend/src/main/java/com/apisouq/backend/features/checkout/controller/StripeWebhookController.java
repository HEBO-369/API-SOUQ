package com.apisouq.backend.features.checkout.controller;

import com.apisouq.backend.features.checkout.service.StripeWebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")

public class StripeWebhookController {

    private final StripeWebhookService webhookService;

    @PostMapping("/stripe")
    public ResponseEntity<Void> handleStripeWebhook(
            @RequestBody String rawPayload,
            @RequestHeader("Stripe-Signature") String signatureHeader
    ) {
        webhookService.handleWebhook(rawPayload, signatureHeader);
        return ResponseEntity.ok().build();
    }
}