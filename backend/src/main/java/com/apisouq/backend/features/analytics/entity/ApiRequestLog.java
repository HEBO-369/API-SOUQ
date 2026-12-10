package com.apisouq.backend.features.analytics.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "api_request_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiRequestLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "buyer_id", nullable = false)
    private Integer buyerId;

    @Column(name = "subscription_id", nullable = false)
    private Integer subscriptionId;

    @Column(name = "api_key_id", nullable = false)
    private Integer apiKeyId;

    @Column(name = "api_id", nullable = false)
    private Integer apiId;

    @Column(name = "endpoint_id", nullable = false)
    private Integer endpointId;

    @Column(name = "status_code")
    private Integer statusCode;
    
    @Column(name = "latency_ms")
    private Integer latencyMs;
    
    @Column(name = "response_size_bytes")
    private Integer responseSizeBytes;
    
    @Column(name = "error_type", length = 100)
    private String errorType;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "country_code", length = 2)
    private String countryCode;
}
