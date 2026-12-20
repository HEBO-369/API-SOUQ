package com.apisouq.backend.features.seller.entity;

import com.apisouq.backend.features.auth.entity.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sellers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SellerEntity {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Builder.Default
    @Column(name = "total_revenue", precision = 12, scale = 2)
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "stripe_account_id", length = 255)
    private String stripeAccountId;

    @Builder.Default
    @Column(name = "transfers_enabled", nullable = false)
    private Boolean transfersEnabled = false;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SellerEntity other)) return false;
        return userId != null && userId.equals(other.userId);
    }


}