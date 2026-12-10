package com.apisouq.backend.features.checkout.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "platform")
public class PlatformProperties {

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @DecimalMax(value = "1.0", inclusive = true)
    private BigDecimal feePercent = new BigDecimal("0.10");

    @NotNull
    @DecimalMin(value = "0.01", inclusive = true)
    private BigDecimal minPaidPrice = new BigDecimal("5.00");

    @NotBlank
    private String currency = "usd";

    public BigDecimal getFeePercent() {
        return feePercent;
    }

    public void setFeePercent(BigDecimal feePercent) {
        this.feePercent = feePercent;
    }

    public BigDecimal getMinPaidPrice() {
        return minPaidPrice;
    }

    public void setMinPaidPrice(BigDecimal minPaidPrice) {
        this.minPaidPrice = minPaidPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}