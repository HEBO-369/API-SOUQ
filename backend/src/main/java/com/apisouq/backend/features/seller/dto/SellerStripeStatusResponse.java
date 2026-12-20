package com.apisouq.backend.features.seller.dto;

public record SellerStripeStatusResponse(String status, boolean connected, boolean transfersEnabled) {
}
