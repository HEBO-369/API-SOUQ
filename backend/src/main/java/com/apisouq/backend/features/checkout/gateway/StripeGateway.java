package com.apisouq.backend.features.checkout.gateway;

public interface StripeGateway {

    StripeCheckoutSessionResult createCheckoutSession(StripeCheckoutSessionCommand command);

    ParsedWebhookEvent verifyAndParseWebhook(String rawPayload, String signatureHeader);

    record StripeCheckoutSessionCommand(
            Integer subscriptionId,
            String planName,
            long amountCents,
            long applicationFeeCents,
            String sellerStripeAccountId
    ) {}

    record StripeCheckoutSessionResult(
            String sessionId,
            String checkoutUrl
    ) {}

    record ParsedWebhookEvent(
            String eventId,
            String eventType,
            String checkoutSessionId,
            String paymentIntentId,
            String stripeAccountId,
            boolean transfersActive
    ) {}
}