package com.apisouq.backend.features.checkout.gateway;

import com.apisouq.backend.features.checkout.config.PlatformProperties;
import com.apisouq.backend.features.checkout.config.StripeProperties;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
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
        throw new UnsupportedOperationException("Not implemented yet");
    }
}