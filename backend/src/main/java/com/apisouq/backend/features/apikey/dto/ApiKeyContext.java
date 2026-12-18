package com.apisouq.backend.features.apikey.dto;

import com.apisouq.backend.features.apikey.entity.ApiKeyStatus;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;

import java.time.LocalDateTime;

public record ApiKeyContext(

        Integer apiKeyId,
        ApiKeyStatus apiKeyStatus,

        Integer subscriptionId,
        SubscriptionStatus subscriptionStatus,

        Integer buyerId,
        Integer apiProjectId,
        Integer planId,

        LocalDateTime startDate,
        LocalDateTime endDate,

        Integer requestsUsed,
        Integer requestLimit,
        Integer rateLimitPerMinute

) {
}