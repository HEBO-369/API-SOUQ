package com.apisouq.backend.features.checkout.gateway;

public interface StripeGateway {

    StripeCheckoutSessionResult createCheckoutSession(StripeCheckoutSessionCommand command);

    ParsedWebhookEvent verifyAndParseWebhook(String rawPayload, String signatureHeader);

    String createExpressAccount(Integer sellerId, String contactEmail);
    String createAccountLink(String accountId);

    boolean isTransfersActive(String accountId);

    String createLoginLink(String accountId);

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