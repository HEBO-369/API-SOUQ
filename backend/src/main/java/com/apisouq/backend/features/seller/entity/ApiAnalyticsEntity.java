package com.apisouq.backend.features.seller.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Formula;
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
public class ApiAnalyticsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "api_id", nullable = false, unique = true)
    private ApiProjectEntity apiProject;

    @Builder.Default
    @Column(name = "total_requests")
    private Long totalRequests = 0L;

    @Builder.Default
    @Column(name = "successful_requests")
    private Long successfulRequests = 0L;

    @Builder.Default
    @Column(name = "failed_requests")
    private Long failedRequests = 0L;

    @Column(name = "success_rate", insertable = false, updatable = false)
    private BigDecimal successRate;

    @Builder.Default
    @Column(name = "average_latency_ms", precision = 10, scale = 2)
    private BigDecimal averageLatencyMs = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "total_response_size_bytes")
    private Long totalResponseSizeBytes = 0L;

    @UpdateTimestamp
    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApiAnalyticsEntity other)) return false;
        return id != null && id.equals(other.id);
    }
}