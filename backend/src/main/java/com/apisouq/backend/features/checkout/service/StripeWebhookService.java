package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.features.checkout.entity.ProcessedWebhookEventEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.ParsedWebhookEvent;
import com.apisouq.backend.features.checkout.repository.ProcessedWebhookEventRepository;
import com.apisouq.backend.features.seller.service.SellerStripeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class StripeWebhookService {

    private final StripeGateway stripeGateway;
    private final ProcessedWebhookEventRepository processedWebhookEventRepository;
    private final FulfillmentService fulfillmentService;
    private final TransactionTemplate transactionTemplate;
    private final SellerStripeService sellerStripeService;

    public void handleWebhook(String rawPayload, String signatureHeader) {
        ParsedWebhookEvent event = stripeGateway.verifyAndParseWebhook(rawPayload, signatureHeader);

        try {
            transactionTemplate.executeWithoutResult(status -> processInTransaction(event));
        } catch (DataIntegrityViolationException e) {
            log.warn("Concurrent or duplicate webhook constraint conflict for event {}: {}",
                    event.eventId(), e.getMostSpecificCause().getMessage());
        }
    }

    private void processInTransaction(ParsedWebhookEvent event) {
        if (processedWebhookEventRepository.existsById(event.eventId())) {
            log.info("Skipping already processed Stripe event: {}", event.eventId());
            return;
        }

        switch (event.eventType()) {
            case "checkout.session.completed" -> fulfillmentService.fulfillCheckoutSession(event);
            case "checkout.session.expired" -> fulfillmentService.expireCheckoutSession(event);
            case "account.updated" -> sellerStripeService.syncTransfersEnabled(event.stripeAccountId(), event.transfersActive());
            default -> log.debug("Ignoring unhandled Stripe event type: {}", event.eventType());
        }

        processedWebhookEventRepository.saveAndFlush(
                ProcessedWebhookEventEntity.builder()
                        .eventId(event.eventId())
                        .eventType(event.eventType())
                        .build()
        );
    }
}