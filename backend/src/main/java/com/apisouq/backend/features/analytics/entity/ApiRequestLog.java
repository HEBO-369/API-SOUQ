package com.apisouq.backend.features.analytics.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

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
    private Long id;

    @Column(name = "request_id", length = 64)
    private String requestId;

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

    @Column(name = "http_method", length = 10)
    private String httpMethod;

    @Column(name = "status_code")
    private Integer statusCode;
    
    @Column(name = "latency_ms")
    private Integer latencyMs;
    
    @Column(name = "response_size_bytes")
    private Integer responseSizeBytes;
    
    @Column(name = "error_type", length = 100)
    private String errorType;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "country_code", length = 2)
    private String countryCode;
}