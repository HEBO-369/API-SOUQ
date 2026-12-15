package com.apisouq.backend.features.apikey.mapper;

import com.apisouq.backend.features.apikey.dto.ApiKeyContext;
import com.apisouq.backend.features.apikey.entity.ApiKeyEntity;
import com.apisouq.backend.features.apikey.errors.ApiKeyLookupException;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ApiKeyContextMapper {

    public ApiKeyContext toContext(ApiKeyEntity apiKey) {

        SubscriptionEntity subscription =
                apiKey.getSubscription();

        SubscriptionPlanEntity plan =
                subscription.getPlan();

        Integer projectId =
                subscription.getApiProject().getId();

        if (!Objects.equals(
                projectId,
                plan.getApiProject().getId()
        )) {
            throw new ApiKeyLookupException(
                    "Subscription and plan project mismatch",
                    null
            );
        }

        return new ApiKeyContext(

                apiKey.getId(),
                apiKey.getStatus(),

                subscription.getId(),
                subscription.getStatus(),

                subscription.getBuyerId(),
                projectId,
                plan.getId(),

                subscription.getStartDate(),
                subscription.getEndDate(),

                subscription.getRequestsUsed(),
                subscription.getRequestLimit(),
                subscription.getRateLimitPerMinute()
        );
    }
}