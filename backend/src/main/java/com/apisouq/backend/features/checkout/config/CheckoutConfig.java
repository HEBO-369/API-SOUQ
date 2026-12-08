package com.apisouq.backend.features.checkout.config;

import com.apisouq.backend.features.checkout.service.CheckoutEligibilityValidator;
import com.apisouq.backend.features.checkout.service.FeeCalculator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({PlatformProperties.class, StripeProperties.class})
public class CheckoutConfig {

    @Bean
    public FeeCalculator feeCalculator(PlatformProperties properties) {
        return new FeeCalculator(properties.getFeePercent(), properties.getMinPaidPrice());
    }
    @Bean
    public CheckoutEligibilityValidator checkoutEligibilityValidator() {
        return new CheckoutEligibilityValidator();
    }
}