package com.apisouq.backend.features.gateway.security;
import java.time.ZoneOffset;
import com.apisouq.backend.features.apikey.dto.ApiKeyContext;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.gateway.error.GatewayException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class SubscriptionAuthorizationService {

    public void authorize(
            ApiKeyContext context,
            Integer requestedProjectId
    ) {

        // 1. Check project ownership

        if (!Objects.equals(
                context.apiProjectId(),
                requestedProjectId
        )) {

            throw forbidden(
                    "Subscription does not belong to this API"
            );
        }

        // 2. Check subscription status

        if (context.subscriptionStatus()
                != SubscriptionStatus.ACTIVE) {

            throw forbidden(
                    "Subscription is not active"
            );
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        // 3. Check subscription start date

        if (context.startDate() == null
                || now.isBefore(context.startDate())) {

            throw forbidden(
                    "Subscription has not started"
            );
        }

        // 4. Check subscription expiration

        if (context.endDate() == null
                || !now.isBefore(context.endDate())) {

            throw forbidden(
                    "Subscription has expired"
            );
        }
    }

    private GatewayException forbidden(String message) {

        return new GatewayException(
                HttpStatus.FORBIDDEN,
                message,
                null
        );
    }
}