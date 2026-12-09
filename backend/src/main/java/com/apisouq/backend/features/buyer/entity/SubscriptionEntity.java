package com.apisouq.backend.features.buyer.entity;

import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="buyer_id",nullable = false)
    private BuyerEntity buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="api_id",nullable = false)
    private ApiProjectEntity apiProject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="plan_id",nullable = false)
    private SubscriptionPlanEntity plan;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private int requestsUsed = 0;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private SubscriptionStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
