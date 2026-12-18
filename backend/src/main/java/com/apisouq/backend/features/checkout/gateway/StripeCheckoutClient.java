package com.apisouq.backend.features.checkout.gateway;

import com.apisouq.backend.features.checkout.config.PlatformProperties;
import com.apisouq.backend.features.checkout.config.StripeProperties;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StripeCheckoutClient implements StripeGateway {

    private final StripeProperties stripeProperties;
    private final PlatformProperties platformProperties;

    @Override
    public StripeCheckoutSessionResult createCheckoutSession(StripeCheckoutSessionCommand command) {
        String successUrl = stripeProperties.getSuccessUrl()
                + "?subscription_id=" + command.subscriptionId()
                + "&session_id={CHECKOUT_SESSION_ID}";

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(stripeProperties.getCancelUrl())
                .putMetadata("subscription_id", String.valueOf(command.subscriptionId()))
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency(platformProperties.getCurrency())
                                                .setUnitAmount(command.amountCents())
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(command.planName())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .setPaymentIntentData(
                        SessionCreateParams.PaymentIntentData.builder()
                                .setApplicationFeeAmount(command.applicationFeeCents())
                                .setTransferData(
                                        SessionCreateParams.PaymentIntentData.TransferData.builder()
                                                .setDestination(command.sellerStripeAccountId())
                                                .build()
                                )
                                .putMetadata("subscription_id", String.valueOf(command.subscriptionId()))
                                .build()
                )
                .build();

        RequestOptions requestOptions = RequestOptions.builder()
                .setApiKey(stripeProperties.getSecretKey())
                .build();

        try {
            Session session = Session.create(params, requestOptions);
            return new StripeCheckoutSessionResult(session.getId(), session.getUrl());
        } catch (StripeException e) {
            throw new RuntimeException("Failed to create Stripe checkout session: " + e.getMessage(), e);
        }
    }

    @Override
    public ParsedWebhookEvent verifyAndParseWebhook(String rawPayload, String signatureHeader) {
        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new IllegalArgumentException("Missing Stripe-Signature header");
        }

        String webhookSecret = stripeProperties.getWebhookSecret();
        if (webhookSecret == null || webhookSecret.isBlank()) {
            throw new RuntimeException("Stripe webhook secret is not configured");
        }

        Event event;
        try {
            event = Webhook.constructEvent(rawPayload, signatureHeader, webhookSecret); // Verify signature and parse event
        } catch (SignatureVerificationException e) {
            throw new IllegalArgumentException("Invalid Stripe webhook signature", e);
        }

        StripeObject stripeObject = extractStripeObject(event);

        String checkoutSessionId = null;
        String paymentIntentId = null;
        String stripeAccountId = null;
        boolean transfersActive = false;

        if (stripeObject instanceof Session session) {
            checkoutSessionId = session.getId();
            paymentIntentId = session.getPaymentIntent();
        } else if (stripeObject instanceof Account account) { // Seller Connect onboarding events (account.updated)
            stripeAccountId = account.getId();
            transfersActive = account.getCapabilities() != null
                    && "active".equalsIgnoreCase(account.getCapabilities().getTransfers());
        }

        return new ParsedWebhookEvent(
                event.getId(),
                event.getType(),
                checkoutSessionId,
                paymentIntentId,
                stripeAccountId,
                transfersActive
        );
    }

    @Override
    public String createExpressAccount(Integer sellerId, String contactEmail) {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }
    @Override
    public String createAccountLink(String accountId) {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }

    @Override
    public boolean isTransfersActive(String accountId) {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }

    @Override
    public String createLoginLink(String accountId) {
        throw new UnsupportedOperationException("Not implemented: SCRUM-265");
    }

    private StripeObject extractStripeObject(Event event) {
        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        if (deserializer.getObject().isPresent()) {
            return deserializer.getObject().get();
        }
        try {
            return deserializer.deserializeUnsafe();
        } catch (EventDataObjectDeserializationException e) {
            return null;
        }
    }
}