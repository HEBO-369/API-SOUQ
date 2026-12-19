package com.apisouq.backend.features.checkout.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "stripe")
public class StripeProperties {
    private String secretKey;
    private String webhookSecret;
    private String successUrl = "http://localhost:4200/checkout/success";
    private String cancelUrl = "http://localhost:4200/marketplace?canceled=true";
    private String onboardingReturnUrl = "http://localhost:4200/seller/stripe/return";
    private String onboardingRefreshUrl = "http://localhost:4200/seller/stripe/refresh";
}