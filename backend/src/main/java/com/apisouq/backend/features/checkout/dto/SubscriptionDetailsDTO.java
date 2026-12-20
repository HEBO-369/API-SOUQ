package com.apisouq.backend.features.checkout.dto;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class SubscriptionDetailsDTO {

    private Integer subscriptionId;

    private Integer apiProjectId;
    private String apiProjectName;

    private Integer planId;
    private String planName;

    private SubscriptionStatus status;

    private BigDecimal purchasedPrice;

    private Integer durationDays;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long remainingDays;

    private Integer requestLimit;
    private Integer requestsUsed;
    private Integer remainingRequests;

    private Integer rateLimitPerMinute;

    private Double usagePercentage;
}