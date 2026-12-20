package com.apisouq.backend.features.buyer.service;

import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.dto.SubscriptionDetailsDTO;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class BuyerSubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    @Transactional(readOnly = true)
    public SubscriptionDetailsDTO getSubscriptionDetails(
            Integer subscriptionId,
            Integer buyerId
    ) {

        SubscriptionEntity subscription = subscriptionRepository
                .findWithDetailsByIdAndBuyerId(subscriptionId, buyerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subscription not found"
                ));

        Integer requestLimit = subscription.getRequestLimit();

        int requestsUsed = subscription.getRequestsUsed() == null
                ? 0
                : subscription.getRequestsUsed();

        Integer remainingRequests = requestLimit == null
                ? null
                : Math.max(0, requestLimit - requestsUsed);

        Double usagePercentage = requestLimit == null || requestLimit <= 0
                ? null
                : (requestsUsed * 100.0) / requestLimit;

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime endDate = subscription.getEndDate();

        Long remainingDays = null;

        SubscriptionStatus status = subscription.getStatus();

        if (endDate != null) {

            long remainingSeconds = Duration.between(now, endDate)
                    .getSeconds();

            remainingDays = Math.max(
                    0L,
                    (long) Math.ceil(remainingSeconds / 86400.0)
            );

            if (status == SubscriptionStatus.ACTIVE
                    && !endDate.isAfter(now)) {

                status = SubscriptionStatus.EXPIRED;
            }
        }

        return SubscriptionDetailsDTO.builder()
                .subscriptionId(subscription.getId())

                .apiProjectId(subscription.getApiProject().getId())
                .apiProjectName(subscription.getApiProject().getTitle())

                .planId(subscription.getPlan().getId())
                .planName(subscription.getPlan().getName())

                .status(status)
                .purchasedPrice(subscription.getPurchasedPrice())

                .durationDays(subscription.getDurationDays())
                .startDate(subscription.getStartDate())
                .endDate(endDate)
                .remainingDays(remainingDays)

                .requestLimit(requestLimit)
                .requestsUsed(requestsUsed)
                .remainingRequests(remainingRequests)
                .rateLimitPerMinute(subscription.getRateLimitPerMinute())
                .usagePercentage(usagePercentage)

                .build();
    }
}