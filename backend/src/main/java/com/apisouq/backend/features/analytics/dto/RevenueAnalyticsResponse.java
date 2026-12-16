package com.apisouq.backend.features.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueAnalyticsResponse {
    private BigDecimal grossRevenue;
    private BigDecimal platformFees;
    private BigDecimal netSellerRevenue;
    private List<DailyRevenue> revenueSeries;
    private List<PlanRevenue> revenueByPlan;

    @Data
    @AllArgsConstructor
    public static class DailyRevenue {
        private LocalDate date;
        private BigDecimal netAmount;
        private long transactionCount;
    }

    @Data
    @AllArgsConstructor
    public static class PlanRevenue {
        private String planName;
        private BigDecimal totalNetRevenue;
        private long transactions;
    }
}