package com.apisouq.backend.features.checkout.gateway;

import com.apisouq.backend.features.checkout.config.PlatformProperties;
import com.apisouq.backend.features.checkout.config.StripeProperties;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.LoginLink;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
@Component
@RequiredArgsConstructor
public class StripeCheckoutClient implements StripeGateway {

    private final StripeProperties stripeProperties;
    private final PlatformProperties platformProperties;
    private static final String STRIPE_API_BASE = "https://api.stripe.com";
    private static final String STRIPE_V2_VERSION = "2026-12-16.preview";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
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
        Map<String, Object> body = Map.of(
                "contact_email", contactEmail,
                "identity", Map.of("country", "US"),
                "dashboard", "express",
                "defaults", Map.of(
                        "responsibilities", Map.of(
                                "fees_collector", "stripe",
                                "losses_collector", "stripe"
                        )
                ),
                "configuration", Map.of(
                        "merchant", Map.of(
                                "capabilities", Map.of(
                                        "card_payments", Map.of("requested", true)
                                )
                        ),
                        "recipient", Map.of(
                                "capabilities", Map.of(
                                        "stripe_balance", Map.of(
                                                "stripe_transfers", Map.of("requested", true)
                                        )
                                )
                        )
                ),
                "metadata", Map.of("sellerId", String.valueOf(sellerId))
        );

        Map<String, Object> response = sendV2Request(
                "POST",
                "/v2/core/accounts",
                body,
//                "seller-v2-account-" + sellerId
                "seller-v2-account-" + sellerId + "-" + contactEmail.toLowerCase()
        );
        return (String) response.get("id");
    }

    @Override
    public String createAccountLink(String accountId) {
        Map<String, Object> body = Map.of(
                "account", accountId,
                "use_case", Map.of(
                        "type", "account_onboarding",
                        "account_onboarding", Map.of(
                                "refresh_url", stripeProperties.getOnboardingRefreshUrl(),
                                "return_url", stripeProperties.getOnboardingReturnUrl()
                        )
                )
        );

        Map<String, Object> response = sendV2Request("POST", "/v2/core/account_links", body, null);
        return (String) response.get("url");
    }

    @Override
    public boolean isTransfersActive(String accountId) {
        Map<String, Object> response = sendV2Request(
                "GET",
                "/v2/core/accounts/" + accountId + "?include[]=configuration.recipient",
                null,
                null
        );

        Object status = nestedValue(
                response,
                "configuration", "recipient", "capabilities", "stripe_balance", "stripe_transfers", "status"
        );
        return status instanceof String s && "active".equalsIgnoreCase(s);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> sendV2Request(String method, String path, Object body, String idempotencyKey) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(STRIPE_API_BASE + path))
                    .header("Authorization", "Bearer " + stripeProperties.getSecretKey())
                    .header("Stripe-Version", STRIPE_V2_VERSION);

            if (idempotencyKey != null) {
                builder.header("Idempotency-Key", idempotencyKey);
            }

            if ("POST".equals(method)) {
                builder.header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonMapper.writeValueAsString(body)));
            } else {
                builder.GET();
            }

            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Stripe v2 API error (" + response.statusCode() + "): " + response.body());
            }
            return jsonMapper.readValue(response.body(), Map.class);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted calling Stripe v2 API", e);
        } catch (Exception e) {
            if (e instanceof RuntimeException re) {
                throw re;
            }
            throw new RuntimeException("Failed to call Stripe v2 API: " + e.getMessage(), e);
        }
    }

    private static Object nestedValue(Map<?, ?> root, String... keys) {
        Object current = root;
        for (String key : keys) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(key);
        }
        return current;
    }
    @Override
    public String createLoginLink(String accountId) {
        try {
            return LoginLink.createOnAccount(accountId, apiKeyOptions()).getUrl();
        } catch (StripeException e) {
            throw new RuntimeException("Failed to create Stripe login link: " + e.getMessage(), e);
        }
    }

    private RequestOptions apiKeyOptions() {
        return RequestOptions.builder()
                .setApiKey(stripeProperties.getSecretKey())
                .build();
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