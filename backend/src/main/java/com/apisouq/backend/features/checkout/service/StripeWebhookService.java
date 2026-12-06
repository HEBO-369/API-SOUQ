package com.apisouq.backend.features.checkout.service;

import org.springframework.stereotype.Service;

@Service
public class StripeWebhookService {

    public void handleWebhook(String rawPayload, String signatureHeader) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}