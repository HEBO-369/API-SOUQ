package com.apisouq.backend.features.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAnalyticsResponse {
    private long activeSubscriptions;
    private long expiredSubscriptions;
    private List<PlanDistribution> planBreakdown;
    private List<TopConsumer> topConsumers;

    @Data
    @AllArgsConstructor
    public static class PlanDistribution {
        private Integer planId;
        private String planName;
        private BigDecimal price;
        private long subscriberCount;
    }

    @Data
    @AllArgsConstructor
    public static class TopConsumer {
        private Integer buyerId;
        private String username;
        private String planName;
        private int requestsUsed;
        private Integer requestLimit;
    }
}