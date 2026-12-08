package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.features.checkout.entity.ProcessedWebhookEventEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.ParsedWebhookEvent;
import com.apisouq.backend.features.checkout.repository.ProcessedWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StripeWebhookService {

    private final StripeGateway stripeGateway;
    private final ProcessedWebhookEventRepository processedWebhookEventRepository;

    @Transactional
    public void handleWebhook(String rawPayload, String signatureHeader) {
        ParsedWebhookEvent event = stripeGateway.verifyAndParseWebhook(rawPayload, signatureHeader);

        if (processedWebhookEventRepository.existsById(event.eventId())) {
            log.info("Skipping already processed Stripe event: {}", event.eventId());
            return;
        }

        switch (event.eventType()) {
            case "checkout.session.completed" -> handleCheckoutSessionCompleted(event);
            case "checkout.session.expired" -> handleCheckoutSessionExpired(event);
            case "account.updated" -> handleAccountUpdated(event);
            default -> log.debug("Ignoring unhandled Stripe event type: {}", event.eventType());
        }

        processedWebhookEventRepository.save(
                ProcessedWebhookEventEntity.builder()
                        .eventId(event.eventId())
                        .eventType(event.eventType())
                        .build()
        );
    }

    private void handleCheckoutSessionCompleted(ParsedWebhookEvent event) {
        log.info("Received checkout.session.completed for session {}", event.checkoutSessionId());
    }

    private void handleCheckoutSessionExpired(ParsedWebhookEvent event) {
        log.info("Received checkout.session.expired for session {}", event.checkoutSessionId());
    }

    private void handleAccountUpdated(ParsedWebhookEvent event) {
        log.info("Received account.updated for account {}", event.stripeAccountId());
    }
}