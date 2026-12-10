package com.apisouq.backend.features.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "api_analytics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "api_id", nullable = false, unique = true)
    private Integer apiId;

    @Column(name = "total_requests")
    @Builder.Default
    private Long totalRequests = 0L;

    @Column(name = "successful_requests")
    @Builder.Default
    private Long successfulRequests = 0L;

    @Column(name = "failed_requests")
    @Builder.Default
    private Long failedRequests = 0L;

    @Column(name = "success_rate", insertable = false, updatable = false)
    private BigDecimal successRate;

    @Column(name = "average_latency_ms", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal averageLatencyMs = BigDecimal.ZERO;

    @Column(name = "total_response_size_bytes")
    @Builder.Default
    private Long totalResponseSizeBytes = 0L;

    @UpdateTimestamp
    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;
}